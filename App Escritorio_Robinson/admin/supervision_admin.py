"""
Módulo de supervisión administrativa, control de consumo y estado de escenarios.
"""

from __future__ import annotations

from dataclasses import dataclass, field
from datetime import datetime
from enum import Enum
from typing import Dict, List


class EstadoEscenario(str, Enum):
    DISPONIBLE = "DISPONIBLE"
    RESERVADA = "RESERVADA"
    EN_USO = "EN_USO"
    MANTENIMIENTO = "MANTENIMIENTO"


@dataclass
class RegistroConsumo:
    codigo_reserva: str
    escenario: str
    inicio_real: str
    fin_real: str | None = None
    horas_consumidas: float = 0.0
    observacion: str = ""


@dataclass
class EscenarioDeportivo:
    codigo: str
    nombre: str
    disciplina: str
    capacidad: int
    estado: EstadoEscenario = EstadoEscenario.DISPONIBLE
    motivo_estado: str = ""


class SupervisorAdmin:
    """Gestiona autorizaciones del rol administrador y control operativo de consumo."""

    def __init__(self) -> None:
        self._escenarios: Dict[str, EscenarioDeportivo] = {
            "FUTBOL_5": EscenarioDeportivo("FUTBOL_5", "Cancha Principal Fútbol 5", "Fútbol", 12),
            "BALONCESTO": EscenarioDeportivo("BALONCESTO", "Coliseo Baloncesto", "Baloncesto", 16),
            "VOLEIBOL": EscenarioDeportivo("VOLEIBOL", "Cancha Múltiple Voleibol", "Voleibol", 14),
            "TENIS": EscenarioDeportivo("TENIS", "Campo de Tenis Norte", "Tenis", 4),
        }
        self._consumos: List[RegistroConsumo] = []

    def listar_escenarios(self) -> List[EscenarioDeportivo]:
        return list(self._escenarios.values())

    def cargar_escenarios(self, escenarios: List[EscenarioDeportivo]) -> None:
        """Reemplaza el catálogo local por el leído de la base de datos compartida."""
        self._escenarios = {e.codigo: e for e in escenarios}

    def cambiar_estado_escenario(
        self,
        codigo_escenario: str,
        nuevo_estado: EstadoEscenario,
        motivo: str = "",
        es_admin: bool = False,
    ) -> EscenarioDeportivo:
        if nuevo_estado == EstadoEscenario.MANTENIMIENTO and not es_admin:
            raise PermissionError("Solo el rol Administrador puede bloquear escenarios por mantenimiento.")

        clave = codigo_escenario.strip().upper()
        escenario = self._escenarios.get(clave)
        if escenario is None:
            raise KeyError(f"Escenario no encontrado: {codigo_escenario}")

        escenario.estado = nuevo_estado
        escenario.motivo_estado = motivo.strip()
        return escenario

    def registrar_checkin(self, codigo_reserva: str, codigo_escenario: str) -> RegistroConsumo:
        escenario = self.cambiar_estado_escenario(
            codigo_escenario,
            EstadoEscenario.EN_USO,
            motivo=f"Uso activo reserva {codigo_reserva}",
            es_admin=True,
        )
        registro = RegistroConsumo(
            codigo_reserva=codigo_reserva,
            escenario=escenario.codigo,
            inicio_real=datetime.now().strftime("%Y-%m-%d %H:%M"),
        )
        self._consumos.append(registro)
        return registro

    def registrar_checkout(
        self,
        codigo_reserva: str,
        horas_consumidas: float,
        observacion: str = "",
    ) -> RegistroConsumo:
        for registro in reversed(self._consumos):
            if registro.codigo_reserva == codigo_reserva and registro.fin_real is None:
                registro.fin_real = datetime.now().strftime("%Y-%m-%d %H:%M")
                registro.horas_consumidas = max(0.0, round(horas_consumidas, 2))
                registro.observacion = observacion.strip()
                self.cambiar_estado_escenario(
                    registro.escenario,
                    EstadoEscenario.DISPONIBLE,
                    motivo="Cierre de jornada",
                    es_admin=True,
                )
                return registro
        raise KeyError(f"No hay check-in activo para la reserva {codigo_reserva}.")

    def listar_consumos(self) -> List[RegistroConsumo]:
        return list(self._consumos)
