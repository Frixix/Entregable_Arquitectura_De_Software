"""
Punto de entrada de la aplicación de escritorio:
Sistema de Reserva de Canchas Deportivas (CUN — Arquitectura de Software).

Integra autenticación institucional/externa, consulta de disponibilidad,
agendamiento, control de consumo, tarifas, reportes y conexión por entorno a DB_Yeison.

Este archivo contiene el controlador (lógica de la aplicación). La interfaz gráfica
vive en `escritorio/interfaz.py` y solo consume los métodos de este controlador.
"""

from __future__ import annotations

import os
import sys
import uuid
from dataclasses import dataclass
from datetime import date
from pathlib import Path
from typing import List

BASE_DIR = Path(__file__).resolve().parent.parent
if str(BASE_DIR) not in sys.path:
    sys.path.insert(0, str(BASE_DIR))

from admin.supervision_admin import EstadoEscenario, SupervisorAdmin
from apis.conexion_bd import ConexionBD
from reportes.generador_reportes import GeneradorReportes
from tarifas.gestion_tarifas import FranjaHoraria, GestorTarifas, TipoUsuario


class EstadoReserva:
    RESERVADA = "RESERVADA"
    EN_USO = "EN_USO"
    FINALIZADA = "FINALIZADA"
    CANCELADA = "CANCELADA"

    ACTIVAS = (RESERVADA, EN_USO)


@dataclass
class SesionUsuario:
    identificacion: str
    nombre: str
    tipo_usuario: TipoUsuario
    es_admin: bool = False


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


class AplicacionReservasEscritorio:
    """Controlador principal de la aplicación de escritorio."""

    def __init__(self) -> None:
        self.bd = ConexionBD()
        self.tarifas = GestorTarifas()
        self.supervisor = SupervisorAdmin()
        self.reportes = GeneradorReportes()
        self.sesion: SesionUsuario | None = None
        self.reservas: List[ReservaLocal] = []

    # ------------------------------------------------------------------ sesión
    def iniciar_sesion(
        self,
        identificacion: str,
        nombre: str,
        tipo_usuario: TipoUsuario,
        es_admin: bool = False,
        pin_admin: str = "",
    ) -> SesionUsuario:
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

    def cerrar_sesion(self) -> None:
        self.sesion = None

    def _requerir_sesion(self) -> SesionUsuario:
        if self.sesion is None:
            raise RuntimeError("Debe iniciar sesión primero.")
        return self.sesion

    def _requerir_admin(self) -> SesionUsuario:
        sesion = self._requerir_sesion()
        if not sesion.es_admin:
            raise PermissionError("Esta acción requiere rol Administrador.")
        return sesion

    # --------------------------------------------------------------- reservas
    def cotizar(
        self, codigo_escenario: str, horas: float, franja: FranjaHoraria = FranjaHoraria.DIURNA
    ) -> int:
        sesion = self._requerir_sesion()
        return self.tarifas.calcular_total(codigo_escenario, sesion.tipo_usuario, horas, franja)

    def crear_reserva(
        self,
        codigo_escenario: str,
        horas: float,
        franja: FranjaHoraria = FranjaHoraria.DIURNA,
        fecha_reserva: str | None = None,
    ) -> ReservaLocal:
        sesion = self._requerir_sesion()

        clave = codigo_escenario.strip().upper()
        escenarios = {e.codigo: e for e in self.supervisor.listar_escenarios()}
        if clave not in escenarios:
            raise KeyError(f"Escenario desconocido: {codigo_escenario}")
        if escenarios[clave].estado == EstadoEscenario.MANTENIMIENTO:
            raise RuntimeError("La cancha seleccionada se encuentra en mantenimiento.")

        fecha = (fecha_reserva or date.today().isoformat()).strip()
        try:
            fecha_obj = date.fromisoformat(fecha)
        except ValueError as exc:
            raise ValueError("La fecha debe tener el formato AAAA-MM-DD.") from exc
        if fecha_obj < date.today():
            raise ValueError("No se puede reservar en una fecha pasada.")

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

    def _buscar_reserva(self, codigo_reserva: str) -> ReservaLocal:
        sesion = self._requerir_sesion()
        for r in self.reservas:
            if r.codigo_reserva == codigo_reserva:
                if not sesion.es_admin and r.identificacion != sesion.identificacion:
                    raise PermissionError("No puede gestionar reservas de otro usuario.")
                return r
        raise KeyError(f"Reserva no encontrada: {codigo_reserva}")

    def cancelar_reserva(self, codigo_reserva: str) -> ReservaLocal:
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.RESERVADA:
            raise RuntimeError(f"Solo se pueden cancelar reservas en estado RESERVADA (actual: {reserva.estado}).")
        reserva.estado = EstadoReserva.CANCELADA
        self._sincronizar_estado_escenario(reserva.escenario)
        return reserva

    # ----------------------------------------------------- control de consumo
    def registrar_checkin(self, codigo_reserva: str) -> ReservaLocal:
        self._requerir_admin()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.RESERVADA:
            raise RuntimeError(f"La reserva no está pendiente de ingreso (estado: {reserva.estado}).")
        escenario = next(e for e in self.supervisor.listar_escenarios() if e.codigo == reserva.escenario)
        if escenario.estado == EstadoEscenario.EN_USO:
            raise RuntimeError("La cancha ya está en uso por otra reserva.")
        if escenario.estado == EstadoEscenario.MANTENIMIENTO:
            raise RuntimeError("La cancha está en mantenimiento.")
        self.supervisor.registrar_checkin(reserva.codigo_reserva, reserva.escenario)
        reserva.estado = EstadoReserva.EN_USO
        return reserva

    def registrar_checkout(self, codigo_reserva: str, horas_consumidas: float, observacion: str = "") -> ReservaLocal:
        self._requerir_admin()
        reserva = self._buscar_reserva(codigo_reserva)
        if reserva.estado != EstadoReserva.EN_USO:
            raise RuntimeError(f"La reserva no tiene un ingreso activo (estado: {reserva.estado}).")
        if horas_consumidas < 0:
            raise ValueError("Las horas consumidas no pueden ser negativas.")
        registro = self.supervisor.registrar_checkout(reserva.codigo_reserva, horas_consumidas, observacion)
        reserva.horas_consumidas = registro.horas_consumidas
        reserva.estado = EstadoReserva.FINALIZADA
        self._sincronizar_estado_escenario(reserva.escenario)
        return reserva

    # -------------------------------------------------- administración
    def bloquear_escenario(self, codigo_escenario: str, motivo: str) -> None:
        self._requerir_admin()
        clave = codigo_escenario.strip().upper()
        if any(r.escenario == clave and r.estado == EstadoReserva.EN_USO for r in self.reservas):
            raise RuntimeError("No se puede bloquear una cancha que está en uso.")
        self.supervisor.cambiar_estado_escenario(
            clave, EstadoEscenario.MANTENIMIENTO, motivo=motivo or "Mantenimiento", es_admin=True
        )

    def habilitar_escenario(self, codigo_escenario: str) -> None:
        self._requerir_admin()
        clave = codigo_escenario.strip().upper()
        self.supervisor.cambiar_estado_escenario(clave, EstadoEscenario.DISPONIBLE, es_admin=True)
        self._sincronizar_estado_escenario(clave)

    def actualizar_tarifa(
        self, codigo_escenario: str, institucional: int, externo: int, recargo_nocturno_pct: float
    ) -> None:
        self._requerir_admin()
        self.tarifas.actualizar_tarifa(codigo_escenario, institucional, externo, recargo_nocturno_pct)

    def _sincronizar_estado_escenario(self, codigo_escenario: str) -> None:
        """Recalcula el estado de la cancha según sus reservas activas (respeta mantenimiento)."""
        escenario = next(
            (e for e in self.supervisor.listar_escenarios() if e.codigo == codigo_escenario), None
        )
        if escenario is None or escenario.estado == EstadoEscenario.MANTENIMIENTO:
            return
        activas = [r for r in self.reservas if r.escenario == codigo_escenario and r.estado in EstadoReserva.ACTIVAS]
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
        ok, msg = app.obtener_diagnostico_bd()
        print(f"[CHECK] Escenarios cargados: {len(app.supervisor.listar_escenarios())}")
        print(f"[CHECK] Diagnóstico BD: ok={ok} | {msg}")
        return 0

    app.lanzar_interfaz_grafica()
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
