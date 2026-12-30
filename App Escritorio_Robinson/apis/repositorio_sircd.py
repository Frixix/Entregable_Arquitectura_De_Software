"""
Repositorio de acceso a la base de datos compartida `sircd` (módulo DB_Yeison).

Sigue exactamente la estructura definida por el equipo de base de datos:
`usuarios`, `canchas`, `horarios`, `reservas`, `historial_reservas`,
`descuentos_usuarios`, `pagos` y `comprobantes`. No crea ni altera tablas.

Toda consulta es parametrizada (marcador `%s`) y válida tanto en MySQL/MariaDB como
en PostgreSQL (Supabase).
"""

from __future__ import annotations

import uuid
from dataclasses import dataclass
from datetime import date, datetime, time, timedelta
from typing import Any, Iterable, Optional

from apis.conexion_bd import ID_ANTERIOR, ConexionBD


# Estados que la BD considera "ocupando" un horario (igual que la app web).
ESTADOS_BD_ACTIVOS = ("PENDIENTE", "CONFIRMADA", "MODIFICADA")


class ErrorBD(RuntimeError):
    """Error de base de datos presentado de forma legible en la interfaz."""


def hora_texto(valor: Any) -> str:
    """Convierte TIME de la BD (timedelta en MySQL, time en PostgreSQL, o str) a 'HH:MM'."""
    if isinstance(valor, timedelta):
        total = int(valor.total_seconds())
        return f"{total // 3600:02d}:{(total % 3600) // 60:02d}"
    if isinstance(valor, time):
        return valor.strftime("%H:%M")
    return str(valor)[:5]


def horas_entre(inicio: Any, fin: Any) -> float:
    def minutos(v: Any) -> int:
        h, m = hora_texto(v).split(":")
        return int(h) * 60 + int(m)

    return max(0.0, round((minutos(fin) - minutos(inicio)) / 60, 2))


def fecha_texto(valor: Any) -> str:
    if isinstance(valor, (date, datetime)):
        return valor.strftime("%Y-%m-%d")
    return str(valor)[:10]


@dataclass(frozen=True)
class Cotizacion:
    tarifa_base: int
    valor_descuento: int
    monto_final: int
    id_descuento: Optional[int] = None
    nombre_descuento: str = ""


def calcular_cotizacion(
    tarifa_hora: float,
    horas: float,
    tipo_usuario_bd: str,
    id_cancha: int,
    deporte: str,
    descuentos: Iterable[dict[str, Any]],
) -> Cotizacion:
    """
    Calcula el valor de una reserva con la estructura de la BD:
    tarifa de la cancha × duración del horario, menos el mejor descuento vigente
    de `descuentos_usuarios` aplicable al tipo de usuario, la cancha o el deporte.
    """
    base = int(round(float(tarifa_hora) * horas))
    tipo = "USUARIO" if tipo_usuario_bd in ("USUARIO", "ADMINISTRADOR") else tipo_usuario_bd

    mejor: Optional[dict[str, Any]] = None
    mejor_valor = 0
    for d in descuentos:
        if d.get("tipo_usuario_aplicable") not in (tipo, "TODOS"):
            continue
        if d.get("id_cancha") is not None and int(d["id_cancha"]) != int(id_cancha):
            continue
        if d.get("deporte") and str(d["deporte"]).strip().lower() != deporte.strip().lower():
            continue
        valor = float(d.get("valor_descuento") or 0)
        if d.get("tipo_descuento") == "PORCENTAJE":
            descuento = int(round(base * valor / 100))
        else:
            descuento = int(round(valor))
        descuento = max(0, min(descuento, base))
        if descuento > mejor_valor:
            mejor, mejor_valor = d, descuento

    return Cotizacion(
        tarifa_base=base,
        valor_descuento=mejor_valor,
        monto_final=base - mejor_valor,
        id_descuento=int(mejor["id_descuento"]) if mejor else None,
        nombre_descuento=str(mejor.get("nombre", "")) if mejor else "",
    )


class RepositorioSIRCD:
    """Operaciones de lectura y escritura sobre la base `sircd`."""

    def __init__(self, bd: ConexionBD) -> None:
        self.bd = bd

    # ------------------------------------------------------------ utilidades
    def _consultar(self, sql: str, params: Iterable[Any] = ()) -> list[dict[str, Any]]:
        try:
            return self.bd.consultar(sql, params)
        except ErrorBD:
            raise
        except Exception as exc:  # noqa: BLE001 - se muestra al usuario
            raise ErrorBD(f"Error consultando la base de datos: {exc}") from exc

    def _transaccion(self, sentencias: list[tuple[str, Iterable[Any]]]) -> list[int]:
        try:
            return self.bd.ejecutar_transaccion(sentencias)
        except Exception as exc:  # noqa: BLE001
            if "uq_reservas_activas" in str(exc):  # otra persona reservó primero desde otra app
                raise ErrorBD("Ese horario acaba de ser reservado por otra persona. Elige otro.") from exc
            raise ErrorBD(f"No se pudo guardar en la base de datos: {exc}") from exc

    @staticmethod
    def _historial(estado_anterior: Optional[str], estado_nuevo: str, detalle: str,
                   id_reserva: Any = ID_ANTERIOR) -> tuple[str, tuple]:
        return (
            "INSERT INTO historial_reservas (id_reserva, estado_anterior, estado_nuevo, detalle) "
            "VALUES (%s, %s, %s, %s)",
            (id_reserva, estado_anterior, estado_nuevo, detalle[:255]),
        )

    # -------------------------------------------------------------- usuarios
    def buscar_usuario(self, identificador: str) -> Optional[dict[str, Any]]:
        """Busca un usuario activo por correo o código de usuario."""
        filas = self._consultar(
            "SELECT id_usuario, tipo_usuario, codigo_usuario, nombre_completo, correo, password_hash "
            # LOWER: PostgreSQL distingue mayúsculas al comparar; MySQL no.
            "FROM usuarios WHERE (LOWER(correo) = LOWER(%s) OR LOWER(codigo_usuario) = LOWER(%s)) "
            "AND activo = 1 LIMIT 1",
            (identificador, identificador),
        )
        return filas[0] if filas else None

    # --------------------------------------------------------------- canchas
    def listar_canchas(self) -> list[dict[str, Any]]:
        return self._consultar(
            "SELECT id_cancha, nombre, deporte, tarifa, estado, restricciones FROM canchas ORDER BY nombre"
        )

    def listar_horarios(self) -> list[dict[str, Any]]:
        return self._consultar(
            "SELECT id_horario, id_cancha, hora_inicio, hora_fin FROM horarios "
            "WHERE activo = 1 ORDER BY id_cancha, hora_inicio"
        )

    def listar_descuentos_vigentes(self, fecha: str) -> list[dict[str, Any]]:
        return self._consultar(
            "SELECT id_descuento, codigo_descuento, nombre, tipo_usuario_aplicable, id_cancha, deporte, "
            "tipo_descuento, valor_descuento FROM descuentos_usuarios "
            "WHERE activo = 1 AND %s BETWEEN fecha_inicio AND fecha_fin",
            (fecha,),
        )

    def cambiar_estado_cancha(self, id_cancha: int, estado: str) -> None:
        self._transaccion([("UPDATE canchas SET estado = %s WHERE id_cancha = %s", (estado, id_cancha))])

    def actualizar_tarifa_cancha(self, id_cancha: int, tarifa: int) -> None:
        self._transaccion([("UPDATE canchas SET tarifa = %s WHERE id_cancha = %s", (tarifa, id_cancha))])

    # -------------------------------------------------------------- reservas
    def listar_reservas(self, id_usuario: Optional[int] = None) -> list[dict[str, Any]]:
        sql = (
            "SELECT r.id_reserva, r.id_usuario, r.id_cancha, r.id_horario, r.fecha_reserva, r.tarifa_base, "
            "r.valor_descuento, r.monto_final, r.estado, r.metodo_pago, h.hora_inicio, h.hora_fin, "
            "u.nombre_completo, u.tipo_usuario "
            "FROM reservas r "
            "JOIN horarios h ON r.id_horario = h.id_horario "
            "JOIN usuarios u ON r.id_usuario = u.id_usuario"
        )
        params: tuple = ()
        if id_usuario is not None:
            sql += " WHERE r.id_usuario = %s"
            params = (id_usuario,)
        sql += " ORDER BY r.fecha_reserva, h.hora_inicio, r.id_reserva"
        return self._consultar(sql, params)

    def horarios_ocupados(self, id_cancha: int, fecha: str) -> set[int]:
        marcadores = ", ".join(["%s"] * len(ESTADOS_BD_ACTIVOS))
        filas = self._consultar(
            f"SELECT id_horario FROM reservas WHERE id_cancha = %s AND fecha_reserva = %s "
            f"AND estado IN ({marcadores})",
            (id_cancha, fecha, *ESTADOS_BD_ACTIVOS),
        )
        return {int(f["id_horario"]) for f in filas}

    def crear_reserva(self, id_usuario: int, id_cancha: int, id_horario: int, fecha: str,
                      cotizacion: Cotizacion) -> int:
        """Inserta la reserva en estado PENDIENTE (como la app web) y su historial."""
        if id_horario in self.horarios_ocupados(id_cancha, fecha):
            raise ErrorBD("Ese horario acaba de ser reservado por otra persona. Elige otro.")
        detalle = "Reserva creada desde la app de escritorio"
        if cotizacion.nombre_descuento:
            detalle += f" con descuento: {cotizacion.nombre_descuento}"
        ids = self._transaccion([
            (
                "INSERT INTO reservas (id_usuario, id_cancha, id_horario, id_descuento, fecha_reserva, "
                "tarifa_base, valor_descuento, monto_final, estado) "
                "VALUES (%s, %s, %s, %s, %s, %s, %s, %s, 'PENDIENTE')",
                (id_usuario, id_cancha, id_horario, cotizacion.id_descuento, fecha,
                 cotizacion.tarifa_base, cotizacion.valor_descuento, cotizacion.monto_final),
            ),
            self._historial(None, "PENDIENTE", detalle),
        ])
        return ids[0]

    def cambiar_estado_reserva(self, id_reserva: int, anterior: str, nuevo: str, detalle: str,
                               motivo_cancelacion: Optional[str] = None) -> None:
        if nuevo == "CANCELADA":
            actualizar = (
                "UPDATE reservas SET estado = %s, motivo_cancelacion = %s WHERE id_reserva = %s AND estado = %s",
                (nuevo, (motivo_cancelacion or detalle)[:255], id_reserva, anterior),
            )
        else:
            actualizar = (
                "UPDATE reservas SET estado = %s WHERE id_reserva = %s AND estado = %s",
                (nuevo, id_reserva, anterior),
            )
        self._transaccion([actualizar, self._historial(anterior, nuevo, detalle, id_reserva)])

    def registrar_pago_presencial(self, id_reserva: int, monto: int, metodo: str) -> str:
        """
        Confirma una reserva PENDIENTE con pago presencial en caja:
        reservas → CONFIRMADA, registro en `pagos` (APROBADO), `comprobantes` e historial.
        Devuelve el código de comprobante.
        """
        sello = f"{datetime.now():%Y%m%d}-{uuid.uuid4().hex[:6].upper()}"
        referencia = f"ESC-{sello}"
        comprobante = f"COMP-ESC-{sello}"
        self._transaccion([
            (
                "UPDATE reservas SET estado = 'CONFIRMADA', metodo_pago = %s "
                "WHERE id_reserva = %s AND estado = 'PENDIENTE'",
                (metodo[:50], id_reserva),
            ),
            (
                "INSERT INTO pagos (id_reserva, monto, pasarela_pago, referencia_transaccion, estado_pago, fecha_pago) "
                "VALUES (%s, %s, %s, %s, 'APROBADO', NOW())",
                (id_reserva, monto, "Caja presencial (escritorio)", referencia),
            ),
            (
                "INSERT INTO comprobantes (id_pago, codigo_comprobante) VALUES (%s, %s)",
                (ID_ANTERIOR, comprobante),
            ),
            self._historial("PENDIENTE", "CONFIRMADA",
                            f"Pago presencial ({metodo}) registrado desde escritorio. Comprobante {comprobante}",
                            id_reserva),
        ])
        return comprobante
