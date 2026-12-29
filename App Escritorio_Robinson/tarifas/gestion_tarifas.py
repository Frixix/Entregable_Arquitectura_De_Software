"""
Módulo de gestión y cálculo de tarifas para el Sistema de Reserva de Canchas Deportivas.

Diferencia perfiles institucionales y externos, franjas diurnas/nocturnas y tipo de escenario.
"""

from __future__ import annotations

from dataclasses import dataclass
from enum import Enum
from typing import Dict


class TipoUsuario(str, Enum):
    INSTITUCIONAL = "INSTITUCIONAL"
    EXTERNO = "EXTERNO"


class FranjaHoraria(str, Enum):
    DIURNA = "DIURNA"
    NOCTURNA = "NOCTURNA"


@dataclass(frozen=True)
class ReglaTarifa:
    """Tarifa base por hora (COP) según escenario y perfil."""

    escenario: str
    tarifa_institucional_hora: int
    tarifa_externo_hora: int
    recargo_nocturno_pct: float = 0.20


CATALOGO_TARIFAS_BASE: Dict[str, ReglaTarifa] = {
    "FUTBOL_5": ReglaTarifa("Fútbol 5", tarifa_institucional_hora=0, tarifa_externo_hora=85000),
    "BALONCESTO": ReglaTarifa("Baloncesto", tarifa_institucional_hora=0, tarifa_externo_hora=65000),
    "VOLEIBOL": ReglaTarifa("Voleibol", tarifa_institucional_hora=0, tarifa_externo_hora=60000),
    "TENIS": ReglaTarifa("Tenis", tarifa_institucional_hora=15000, tarifa_externo_hora=55000),
}


class GestorTarifas:
    """Administra reglas tarifarias y calcula el valor total de una reserva."""

    def __init__(self, catalogo: Dict[str, ReglaTarifa] | None = None) -> None:
        self._catalogo: Dict[str, ReglaTarifa] = dict(catalogo or CATALOGO_TARIFAS_BASE)

    def listar_reglas(self) -> list[ReglaTarifa]:
        return list(self._catalogo.values())

    def catalogo(self) -> Dict[str, ReglaTarifa]:
        """Copia del catálogo indexado por código de escenario."""
        return dict(self._catalogo)

    def cargar_catalogo(self, catalogo: Dict[str, ReglaTarifa]) -> None:
        """Reemplaza el catálogo (p. ej. con las tarifas leídas de la base de datos)."""
        self._catalogo = dict(catalogo)

    def actualizar_tarifa(
        self,
        codigo_escenario: str,
        tarifa_institucional: int,
        tarifa_externo: int,
        recargo_nocturno_pct: float = 0.20,
    ) -> ReglaTarifa:
        clave = codigo_escenario.strip().upper()
        if tarifa_institucional < 0 or tarifa_externo < 0:
            raise ValueError("Las tarifas no pueden ser negativas.")
        if not 0.0 <= recargo_nocturno_pct <= 1.0:
            raise ValueError("El recargo nocturno debe estar entre 0.0 y 1.0.")

        actual = self._catalogo.get(clave)
        nombre = actual.escenario if actual else clave.replace("_", " ").title()
        nueva = ReglaTarifa(
            escenario=nombre,
            tarifa_institucional_hora=tarifa_institucional,
            tarifa_externo_hora=tarifa_externo,
            recargo_nocturno_pct=recargo_nocturno_pct,
        )
        self._catalogo[clave] = nueva
        return nueva

    def calcular_total(
        self,
        codigo_escenario: str,
        tipo_usuario: TipoUsuario,
        horas: float,
        franja: FranjaHoraria = FranjaHoraria.DIURNA,
    ) -> int:
        if horas <= 0:
            raise ValueError("La duración de la reserva debe ser mayor a cero horas.")

        clave = codigo_escenario.strip().upper()
        regla = self._catalogo.get(clave)
        if regla is None:
            raise KeyError(f"No existe regla tarifaria para el escenario '{codigo_escenario}'.")

        base_hora = (
            regla.tarifa_institucional_hora
            if tipo_usuario == TipoUsuario.INSTITUCIONAL
            else regla.tarifa_externo_hora
        )
        subtotal = base_hora * horas
        if franja == FranjaHoraria.NOCTURNA and base_hora > 0:
            subtotal *= 1.0 + regla.recargo_nocturno_pct

        return int(round(subtotal))
