"""
Punto de entrada de la aplicación de escritorio:
Sistema de Reserva de Canchas Deportivas (CUN — Arquitectura de Software).

Integra autenticación institucional/externa, consulta de disponibilidad,
agendamiento, control de consumo, tarifas, reportes y conexión por entorno a DB_Yeison.

Funciona en dos modos:
- **Modo base de datos:** si la conexión a `sircd` (DB_Yeison) responde, todo se lee y
  se guarda allí: usuarios, canchas, horarios, descuentos, reservas, pagos e historial.
- **Modo local:** si no hay conexión, usa un catálogo de demostración en memoria.

Este archivo contiene el controlador (lógica de la aplicación). La interfaz gráfica
vive en `escritorio/interfaz.py` y solo consume los métodos de este controlador.
"""

from __future__ import annotations

import os
import sys
import uuid
from dataclasses import dataclass
from datetime import date, datetime
from pathlib import Path
from typing import Any, List

BASE_DIR = Path(__file__).resolve().parent.parent
if str(BASE_DIR) not in sys.path:
    sys.path.insert(0, str(BASE_DIR))

from admin.supervision_admin import EscenarioDeportivo, EstadoEscenario, SupervisorAdmin
from apis.conexion_bd import ConexionBD
from apis.repositorio_sircd import (
    Cotizacion,
    RepositorioSIRCD,
    calcular_cotizacion,
    fecha_texto,
    hora_texto,
    horas_entre,
)
from reportes.generador_reportes import GeneradorReportes
from tarifas.gestion_tarifas import FranjaHoraria, GestorTarifas, ReglaTarifa, TipoUsuario

# Desde esta hora un horario se considera nocturno.
HORA_INICIO_NOCHE = 18


class EstadoReserva:
    PENDIENTE = "PENDIENTE"  # creada, falta el pago (solo modo base de datos)
    RESERVADA = "RESERVADA"
    EN_USO = "EN_USO"
    FINALIZADA = "FINALIZADA"
    CANCELADA = "CANCELADA"

    ACTIVAS = (PENDIENTE, RESERVADA, EN_USO)
    CANCELABLES = (PENDIENTE, RESERVADA)


# Equivalencia entre los estados de `reservas.estado` (BD) y los de la app.
ESTADO_DESDE_BD = {
    "PENDIENTE": EstadoReserva.PENDIENTE,
    "CONFIRMADA": EstadoReserva.RESERVADA,
    "MODIFICADA": EstadoReserva.RESERVADA,
    "COMPLETADA": EstadoReserva.FINALIZADA,
    "CANCELADA": EstadoReserva.CANCELADA,
}


def tipo_desde_bd(tipo_bd: str) -> TipoUsuario:
    """`usuarios.tipo_usuario` → perfil de tarifa de la app (USUARIO/ADMIN = institucional)."""
    return TipoUsuario.EXTERNO if tipo_bd == "EXTERNO" else TipoUsuario.INSTITUCIONAL


def verificar_contrasena(contrasena: str, password_hash: str) -> bool:
    """Valida contra el hash bcrypt de `usuarios.password_hash` (formato PHP `$2y$`)."""
    try:
        import bcrypt  # type: ignore
    except ImportError as exc:
        raise RuntimeError("Falta la librería 'bcrypt'. Instala requirements.txt.") from exc
    try:
        return bcrypt.checkpw(contrasena.encode("utf-8"), password_hash.encode("utf-8"))
    except ValueError:
        # Hash con formato inválido (p. ej. los hash de ejemplo del dump).
        return False


@dataclass
class SesionUsuario:
    identificacion: str
    nombre: str
    tipo_usuario: TipoUsuario
    es_admin: bool = False
    id_usuario: int | None = None  # solo en modo base de datos
    tipo_bd: str = ""


@dataclass
class ReservaLocal:
    codigo_reserva: str
    escenario: str
    fecha: str
    franja: str
    usuario: str
    tipo_usuario: str
    estado: str
    horas_reservadas: float
    horas_consumidas: float
    valor_cop: int
    identificacion: str = ""
    horario: str = ""
    id_bd: int | None = None


class AplicacionReservasEscritorio:
    """Controlador principal de la aplicación de escritorio."""

    def __init__(self) -> None:
        self.bd = ConexionBD()
        self.repo = RepositorioSIRCD(self.bd)
        self.tarifas = GestorTarifas()
        self.supervisor = SupervisorAdmin()
        self.reportes = GeneradorReportes()
        self.sesion: SesionUsuario | None = None
        self.reservas: List[ReservaLocal] = []

        self.modo_bd = False
        self.mensaje_bd = ""
        # Datos auxiliares del modo base de datos
        self._canchas_bd: dict[str, dict[str, Any]] = {}
        self._horarios_bd: dict[str, list[dict[str, Any]]] = {}
        self._descuentos_bd: list[dict[str, Any]] = []
        # La BD no tiene estado "en uso": el check-in se lleva en memoria por reserva.
        self._en_uso: set[int] = set()
        self._horas_consumidas: dict[int, float] = {}
        self._motivos_bloqueo: dict[str, str] = {}

    # ------------------------------------------------------------ conexión
    def conectar_bd(self) -> tuple[bool, str]:
        """Prueba la conexión; si responde, activa el modo base de datos y carga los datos."""
        ok, mensaje = self.bd.probar_conexion()
        self.modo_bd, self.mensaje_bd = ok, mensaje
        if ok:
            try:
                self.refrescar()
            except RuntimeError as exc:
                self.modo_bd, self.mensaje_bd = False, str(exc)
                return False, self.mensaje_bd
        return ok, mensaje

    @staticmethod
    def codigo_cancha(id_cancha: int) -> str:
        return f"CANCHA_{int(id_cancha)}"

    def refrescar(self) -> None:
        """Vuelve a leer canchas, tarifas y reservas de la BD (no hace nada en modo local)."""
        if not self.modo_bd:
            return
        hoy = date.today().isoformat()
        canchas = self.repo.listar_canchas()
        horarios = self.repo.listar_horarios()
        self._descuentos_bd = self.repo.listar_descuentos_vigentes(hoy)

        self._canchas_bd = {self.codigo_cancha(c["id_cancha"]): c for c in canchas}
        self._horarios_bd = {codigo: [] for codigo in self._canchas_bd}
        for h in horarios:
            codigo = self.codigo_cancha(h["id_cancha"])
            if codigo in self._horarios_bd:
                self._horarios_bd[codigo].append(h)

        escenarios, catalogo = [], {}
        for codigo, c in self._canchas_bd.items():
            fuera = c["estado"] in ("MANTENIMIENTO", "INACTIVA")
            motivo = ""
            if fuera:
                motivo = self._motivos_bloqueo.get(codigo) or (
                    "Cancha inactiva" if c["estado"] == "INACTIVA" else (c.get("restricciones") or "")
                )
            escenarios.append(EscenarioDeportivo(
                codigo=codigo, nombre=c["nombre"], disciplina=c["deporte"], capacidad=0,
                estado=EstadoEscenario.MANTENIMIENTO if fuera else EstadoEscenario.DISPONIBLE,
                motivo_estado=motivo,
            ))
            tarifa = int(round(float(c["tarifa"])))
            institucional = calcular_cotizacion(tarifa, 1, "USUARIO", c["id_cancha"], c["deporte"],
                                                self._descuentos_bd).monto_final
            catalogo[codigo] = ReglaTarifa(c["nombre"], institucional, tarifa, recargo_nocturno_pct=0.0)
        self.supervisor.cargar_escenarios(escenarios)
        self.tarifas.cargar_catalogo(catalogo)

        self.reservas = []
        if self.sesion is not None and self.sesion.id_usuario is not None:
            filtro = None if self.sesion.es_admin else self.sesion.id_usuario
            for r in self.repo.listar_reservas(filtro):
                self.reservas.append(self._reserva_desde_bd(r))

        for codigo in self._canchas_bd:
            self._sincronizar_estado_escenario(codigo)

    def _reserva_desde_bd(self, r: dict[str, Any]) -> ReservaLocal:
        id_reserva = int(r["id_reserva"])
        estado = ESTADO_DESDE_BD.get(r["estado"], r["estado"])
        if estado == EstadoReserva.RESERVADA and id_reserva in self._en_uso:
            estado = EstadoReserva.EN_USO
        inicio, fin = hora_texto(r["hora_inicio"]), hora_texto(r["hora_fin"])
        horas = horas_entre(r["hora_inicio"], r["hora_fin"])
        consumidas = self._horas_consumidas.get(id_reserva, horas if estado == EstadoReserva.FINALIZADA else 0.0)
        return ReservaLocal(
            codigo_reserva=f"RES-{id_reserva:04d}",
            escenario=self.codigo_cancha(r["id_cancha"]),
            fecha=fecha_texto(r["fecha_reserva"]),
            franja=(FranjaHoraria.NOCTURNA if int(inicio[:2]) >= HORA_INICIO_NOCHE else FranjaHoraria.DIURNA).value,
            usuario=r["nombre_completo"],
            tipo_usuario=tipo_desde_bd(r["tipo_usuario"]).value,
            estado=estado,
            horas_reservadas=horas,
            horas_consumidas=consumidas,
            valor_cop=int(round(float(r["monto_final"] or 0))),
            identificacion=str(r["id_usuario"]),
            horario=f"{inicio} – {fin}",
            id_bd=id_reserva,
        )

    # ------------------------------------------------------------------ sesión
    def iniciar_sesion(
        self,
        identificacion: str,
        nombre: str,
        tipo_usuario: TipoUsuario,
        es_admin: bool = False,
        pin_admin: str = "",
    ) -> SesionUsuario:
        """Inicio de sesión del modo local (sin base de datos)."""
        if not identificacion.strip() or not nombre.strip():
            raise ValueError("Identificación y nombre son obligatorios.")
        if es_admin:
            pin_esperado = os.getenv("APP_ADMIN_PIN", "").strip()
            if pin_esperado and pin_admin.strip() != pin_esperado:
                raise PermissionError("PIN de administrador incorrecto.")
        self.sesion = SesionUsuario(
            identificacion=identificacion.strip(),
            nombre=nombre.strip(),
            tipo_usuario=tipo_usuario,
            es_admin=es_admin,
        )
        return self.sesion

    def iniciar_sesion_bd(self, identificador: str, contrasena: str) -> SesionUsuario:
        """Inicio de sesión contra la tabla `usuarios` (correo o código + contraseña)."""
        if not identificador.strip() or not contrasena:
            raise ValueError("Escribe tu correo (o código) y tu contraseña.")
        usuario = self.repo.buscar_usuario(identificador.strip())
        if usuario is None:
            raise PermissionError("El usuario no está registrado o está inactivo.")
        if not verificar_contrasena(contrasena, usuario["password_hash"] or ""):
            raise PermissionError("Contraseña incorrecta.")
        self.sesion = SesionUsuario(
            identificacion=str(usuario["id_usuario"]),
            nombre=usuario["nombre_completo"],
            tipo_usuario=tipo_desde_bd(usuario["tipo_usuario"]),
            es_admin=usuario["tipo_usuario"] == "ADMINISTRADOR",
            id_usuario=int(usuario["id_usuario"]),
            tipo_bd=usuario["tipo_usuario"],
        )
        self.refrescar()
        return self.sesion

    def cerrar_sesion(self) -> None:
        self.sesion = None
        if self.modo_bd:
            self.reservas = []

    def _requerir_sesion(self) -> SesionUsuario:
        if self.sesion is None:
            raise RuntimeError("Debe iniciar sesión primero.")
        return self.sesion

    def _requerir_admin(self) -> SesionUsuario:
        sesion = self._requerir_sesion()
        if not sesion.es_admin:
            raise PermissionError("Esta acción requiere rol Administrador.")
        return sesion

    # ------------------------------------------------- horarios (modo BD)
    def horarios_de_cancha(self, codigo_escenario: str, fecha: str) -> list[dict[str, Any]]:
        """Horarios activos de la cancha con su disponibilidad en la fecha indicada."""
        clave = codigo_escenario.strip().upper()
        cancha = self._canchas_bd.get(clave)
        if cancha is None:
            return []
        ocupados = self.repo.horarios_ocupados(cancha["id_cancha"], fecha)
        # El mismo día no se reservan horas que ya empezaron.
        ahora = datetime.now().strftime("%H:%M") if fecha == date.today().isoformat() else ""
        resultado = []
        for h in self._horarios_bd.get(clave, []):
            inicio = hora_texto(h["hora_inicio"])
            resultado.append({
                "id_horario": int(h["id_horario"]),
                "texto": f"{inicio} – {hora_texto(h['hora_fin'])}",
                "horas": horas_entre(h["hora_inicio"], h["hora_fin"]),
                "nocturno": int(inicio[:2]) >= HORA_INICIO_NOCHE,
                "ocupado": int(h["id_horario"]) in ocupados,
                "pasado": inicio <= ahora,
            })
        return resultado

    def cotizar_horario(self, codigo_escenario: str, id_horario: int) -> Cotizacion:
        sesion = self._requerir_sesion()
        clave = codigo_escenario.strip().upper()
        cancha = self._canchas_bd.get(clave)
        if cancha is None:
            raise KeyError(f"Escenario desconocido: {codigo_escenario}")
        horario = next((h for h in self._horarios_bd.get(clave, []) if int(h["id_horario"]) == id_horario), None)
        if horario is None:
            raise KeyError("Elige un horario disponible.")
        return calcular_cotizacion(
            cancha["tarifa"], horas_entre(horario["hora_inicio"], horario["hora_fin"]),
            sesion.tipo_bd or "USUARIO", cancha["id_cancha"], cancha["deporte"], self._descuentos_bd,
        )

    # --------------------------------------------------------------- reservas
    def cotizar(
        self, codigo_escenario: str, horas: float, franja: FranjaHoraria = FranjaHoraria.DIURNA
    ) -> int:
        sesion = self._requerir_sesion()
        return self.tarifas.calcular_total(codigo_escenario, sesion.tipo_usuario, horas, franja)

    def _validar_fecha_y_cancha(self, clave: str, fecha_reserva: str | None) -> str:
        escenarios = {e.codigo: e for e in self.supervisor.listar_escenarios()}
        if clave not in escenarios:
            raise KeyError("Elige una cancha.")
        if escenarios[clave].estado == EstadoEscenario.MANTENIMIENTO:
            raise RuntimeError("La cancha seleccionada se encuentra en mantenimiento.")
        fecha = (fecha_reserva or date.today().isoformat()).strip()
        try:
            fecha_obj = date.fromisoformat(fecha)
        except ValueError as exc:
            raise ValueError("La fecha debe tener el formato AAAA-MM-DD.") from exc
        if fecha_obj < date.today():
            raise ValueError("No se puede reservar en una fecha pasada.")
        return fecha

    def crear_reserva_bd(self, codigo_escenario: str, id_horario: int | None, fecha_reserva: str) -> ReservaLocal:
        """Crea la reserva en `sircd` (estado PENDIENTE, igual que la app web)."""
        sesion = self._requerir_sesion()
        if not self.modo_bd or sesion.id_usuario is None:
            raise RuntimeError("No hay conexión con la base de datos.")
        clave = codigo_escenario.strip().upper()
        fecha = self._validar_fecha_y_cancha(clave, fecha_reserva)
        if id_horario is None:
            raise ValueError("Elige un horario.")
        disponibles = {h["id_horario"]: h for h in self.horarios_de_cancha(clave, fecha)}
        if id_horario not in disponibles:
            raise KeyError("El horario no pertenece a esta cancha.")
        if disponibles[id_horario]["ocupado"]:
            raise RuntimeError("Ese horario ya está reservado en esa fecha. Elige otro.")
        if disponibles[id_horario]["pasado"]:
            raise RuntimeError("Ese horario ya empezó. Elige una hora más tarde u otra fecha.")
        cotizacion = self.cotizar_horario(clave, id_horario)
        id_reserva = self.repo.crear_reserva(
            sesion.id_usuario, self._canchas_bd[clave]["id_cancha"], id_horario, fecha, cotizacion
        )
        self.refrescar()
        return self._reserva_por_id(id_reserva)

    def crear_reserva(
        self,
        codigo_escenario: str,
        horas: float,
        franja: FranjaHoraria = FranjaHoraria.DIURNA,
        fecha_reserva: str | None = None,
    ) -> ReservaLocal:
        """Crea una reserva en memoria (modo local)."""
        sesion = self._requerir_sesion()
        clave = codigo_escenario.strip().upper()
        fecha = self._validar_fecha_y_cancha(clave, fecha_reserva)

        for r in self.reservas:
            if (
                r.escenario == clave
                and r.fecha == fecha
                and r.franja == franja.value
                and r.estado in EstadoReserva.ACTIVAS
            ):
                raise RuntimeError(
                    f"{clave} ya está reservada el {fecha} en franja {franja.value} ({r.codigo_reserva})."
                )

        valor = self.tarifas.calcular_total(
            codigo_escenario=clave,
            tipo_usuario=sesion.tipo_usuario,
            horas=horas,
            franja=franja,
        )
        reserva = ReservaLocal(
            codigo_reserva=f"RES-{uuid.uuid4().hex[:6].upper()}",
            escenario=clave,
            fecha=fecha,
            franja=franja.value,
            usuario=sesion.nombre,
            tipo_usuario=sesion.tipo_usuario.value,
            estado=EstadoReserva.RESERVADA,
            horas_reservadas=horas,
            horas_consumidas=0.0,
            valor_cop=valor,
            identificacion=sesion.identificacion,
        )
        self.reservas.append(reserva)
        self._sincronizar_estado_escenario(clave)
        return reserva

    def listar_reservas_visibles(self) -> List[ReservaLocal]:
        """El administrador ve todas las reservas; los demás usuarios solo las propias."""
        sesion = self._requerir_sesion()
        if sesion.es_admin:
            return list(self.reservas)
        return [r for r in self.reservas if r.identificacion == sesion.identificacion]

    def _reserva_por_id(self, id_reserva: int) -> ReservaLocal:
        reserva = next((r for r in self.reservas if r.id_bd == id_reserva), None)
        if reserva is None:
            raise KeyError(f"Reserva no encontrada: {id_reserva}")
        return reserva

    def _buscar_reserva(self, codigo_reserva: str) -> ReservaLocal:
        sesion = self._requerir_sesion()
        for r in self.reservas:
            if r.codigo_reserva == codigo_reserva:
                if not sesion.es_admin and r.identificacion != sesion.identificacion:
                    raise PermissionError("No puede gestionar reservas de otro usuario.")
                return r
        raise KeyError(f"Reserva no encontrada: {codigo_reserva}")

    def cancelar_reserva(self, codigo_reserva: str) -> ReservaLocal:
        self.refrescar()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado not in EstadoReserva.CANCELABLES:
            raise RuntimeError(f"Esta reserva ya no se puede cancelar (estado: {reserva.estado}).")
        if self.modo_bd and reserva.id_bd is not None:
            anterior = "PENDIENTE" if reserva.estado == EstadoReserva.PENDIENTE else "CONFIRMADA"
            self.repo.cambiar_estado_reserva(reserva.id_bd, anterior, "CANCELADA",
                                             "Cancelada desde la app de escritorio",
                                             motivo_cancelacion="Cancelación solicitada desde escritorio")
            self.refrescar()
            return self._reserva_por_id(reserva.id_bd)
        reserva.estado = EstadoReserva.CANCELADA
        self._sincronizar_estado_escenario(reserva.escenario)
        return reserva

    def confirmar_pago(self, codigo_reserva: str, metodo: str = "Efectivo") -> str:
        """Admin: registra el pago presencial de una reserva PENDIENTE (pagos + comprobante)."""
        self._requerir_admin()
        self.refrescar()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.PENDIENTE or reserva.id_bd is None:
            raise RuntimeError("Solo se puede registrar el pago de reservas pendientes.")
        comprobante = self.repo.registrar_pago_presencial(reserva.id_bd, reserva.valor_cop, metodo.strip() or "Efectivo")
        self.refrescar()
        return comprobante

    # ----------------------------------------------------- control de consumo
    def registrar_checkin(self, codigo_reserva: str) -> ReservaLocal:
        self._requerir_admin()
        self.refrescar()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.RESERVADA:
            detalle = " Primero registra el pago." if reserva.estado == EstadoReserva.PENDIENTE else ""
            raise RuntimeError(f"La reserva no está lista para el ingreso (estado: {reserva.estado}).{detalle}")
        if self.modo_bd and reserva.fecha != date.today().isoformat():
            raise RuntimeError(f"El ingreso solo se registra el día de la reserva ({reserva.fecha}).")
        escenario = next(e for e in self.supervisor.listar_escenarios() if e.codigo == reserva.escenario)
        if escenario.estado == EstadoEscenario.EN_USO:
            raise RuntimeError("La cancha ya está en uso por otra reserva.")
        if escenario.estado == EstadoEscenario.MANTENIMIENTO:
            raise RuntimeError("La cancha está en mantenimiento.")
        self.supervisor.registrar_checkin(reserva.codigo_reserva, reserva.escenario)
        reserva.estado = EstadoReserva.EN_USO
        if reserva.id_bd is not None:
            self._en_uso.add(reserva.id_bd)
        return reserva

    def registrar_checkout(self, codigo_reserva: str, horas_consumidas: float, observacion: str = "") -> ReservaLocal:
        self._requerir_admin()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.EN_USO:
            raise RuntimeError(f"La reserva no tiene un ingreso activo (estado: {reserva.estado}).")
        if horas_consumidas < 0:
            raise ValueError("Las horas consumidas no pueden ser negativas.")
        if self.modo_bd and reserva.id_bd is not None:
            detalle = f"Uso finalizado desde escritorio: {horas_consumidas:g} h consumidas"
            if observacion.strip():
                detalle += f". Novedades: {observacion.strip()}"
            self.repo.cambiar_estado_reserva(reserva.id_bd, "CONFIRMADA", "COMPLETADA", detalle)
        registro = self.supervisor.registrar_checkout(reserva.codigo_reserva, horas_consumidas, observacion)
        reserva.horas_consumidas = registro.horas_consumidas
        reserva.estado = EstadoReserva.FINALIZADA
        if reserva.id_bd is not None:
            self._en_uso.discard(reserva.id_bd)
            self._horas_consumidas[reserva.id_bd] = registro.horas_consumidas
            self.refrescar()
            return self._reserva_por_id(reserva.id_bd)
        self._sincronizar_estado_escenario(reserva.escenario)
        return reserva

    # -------------------------------------------------- administración
    def bloquear_escenario(self, codigo_escenario: str, motivo: str) -> None:
        self._requerir_admin()
        clave = codigo_escenario.strip().upper()
        if any(r.escenario == clave and r.estado == EstadoReserva.EN_USO for r in self.reservas):
            raise RuntimeError("No se puede bloquear una cancha que está en uso.")
        if self.modo_bd and clave in self._canchas_bd:
            self.repo.cambiar_estado_cancha(self._canchas_bd[clave]["id_cancha"], "MANTENIMIENTO")
            self._motivos_bloqueo[clave] = motivo or "Mantenimiento"
            self.refrescar()
            return
        self.supervisor.cambiar_estado_escenario(
            clave, EstadoEscenario.MANTENIMIENTO, motivo=motivo or "Mantenimiento", es_admin=True
        )

    def habilitar_escenario(self, codigo_escenario: str) -> None:
        self._requerir_admin()
        clave = codigo_escenario.strip().upper()
        if self.modo_bd and clave in self._canchas_bd:
            self.repo.cambiar_estado_cancha(self._canchas_bd[clave]["id_cancha"], "DISPONIBLE")
            self._motivos_bloqueo.pop(clave, None)
            self.refrescar()
            return
        self.supervisor.cambiar_estado_escenario(clave, EstadoEscenario.DISPONIBLE, es_admin=True)
        self._sincronizar_estado_escenario(clave)

    def actualizar_tarifa(
        self, codigo_escenario: str, institucional: int, externo: int, recargo_nocturno_pct: float
    ) -> None:
        self._requerir_admin()
        clave = codigo_escenario.strip().upper()
        if self.modo_bd and clave in self._canchas_bd:
            # En la BD la cancha tiene una sola tarifa; lo institucional sale de `descuentos_usuarios`.
            if externo < 0:
                raise ValueError("La tarifa no puede ser negativa.")
            self.repo.actualizar_tarifa_cancha(self._canchas_bd[clave]["id_cancha"], externo)
            self.refrescar()
            return
        self.tarifas.actualizar_tarifa(clave, institucional, externo, recargo_nocturno_pct)

    def _sincronizar_estado_escenario(self, codigo_escenario: str) -> None:
        """Recalcula el estado de la cancha según sus reservas activas (respeta mantenimiento)."""
        escenario = next(
            (e for e in self.supervisor.listar_escenarios() if e.codigo == codigo_escenario), None
        )
        if escenario is None or escenario.estado == EstadoEscenario.MANTENIMIENTO:
            return
        hoy = date.today().isoformat()
        activas = [
            r for r in self.reservas
            if r.escenario == codigo_escenario and r.estado in EstadoReserva.ACTIVAS
            and (not self.modo_bd or r.fecha == hoy)  # con BD: ocupación del día
        ]
        if any(r.estado == EstadoReserva.EN_USO for r in activas):
            nuevo = EstadoEscenario.EN_USO
        elif activas:
            nuevo = EstadoEscenario.RESERVADA
        else:
            nuevo = EstadoEscenario.DISPONIBLE
        self.supervisor.cambiar_estado_escenario(codigo_escenario, nuevo, es_admin=True)

    # ---------------------------------------------------------------- otros
    def obtener_diagnostico_bd(self) -> tuple[bool, str]:
        return self.bd.probar_conexion()

    def lanzar_interfaz_grafica(self) -> None:
        try:
            from escritorio.interfaz import InterfazReservas
        except ModuleNotFoundError as exc:
            if exc.name != "customtkinter":
                raise
            raise SystemExit(
                "Falta la librería de interfaz 'customtkinter'.\n"
                "Instálala con:  python -m pip install -r requirements.txt"
            ) from exc

        InterfazReservas(self).ejecutar()


def main() -> int:
    app = AplicacionReservasEscritorio()
    if "--check" in sys.argv:
        ok, msg = app.conectar_bd()
        print(f"[CHECK] Modo: {'base de datos (sircd)' if app.modo_bd else 'local (sin base de datos)'}")
        print(f"[CHECK] Escenarios cargados: {len(app.supervisor.listar_escenarios())}")
        print(f"[CHECK] Diagnóstico BD: ok={ok} | {msg}")
        return 0

    app.lanzar_interfaz_grafica()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
