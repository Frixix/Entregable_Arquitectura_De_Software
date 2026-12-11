"""
Módulo de generación de reportes operativos y financieros para la app de escritorio.
"""

from __future__ import annotations

import csv
from dataclasses import dataclass
from datetime import datetime
from pathlib import Path
from typing import Iterable, Mapping, Any


@dataclass(frozen=True)
class ResumenOcupacion:
    total_reservas: int
    horas_reservadas: float
    horas_consumidas: float
    recaudo_estimado_cop: int
    reservas_institucionales: int
    reservas_externas: int


class GeneradorReportes:
    """Consolida métricas de reservas y exporta reportes tabulares CSV."""

    def generar_resumen(self, registros: Iterable[Mapping[str, Any]]) -> ResumenOcupacion:
        lista = list(registros)
        total = len(lista)
        horas_res = sum(float(r.get("horas_reservadas", 0.0)) for r in lista)
        horas_cons = sum(float(r.get("horas_consumidas", 0.0)) for r in lista)
        recaudo = sum(int(r.get("valor_cop", 0)) for r in lista)
        inst = sum(1 for r in lista if str(r.get("tipo_usuario", "")).upper() == "INSTITUCIONAL")
        ext = sum(1 for r in lista if str(r.get("tipo_usuario", "")).upper() == "EXTERNO")

        return ResumenOcupacion(
            total_reservas=total,
            horas_reservadas=round(horas_res, 2),
            horas_consumidas=round(horas_cons, 2),
            recaudo_estimado_cop=recaudo,
            reservas_institucionales=inst,
            reservas_externas=ext,
        )

    def formatear_reporte_texto(self, registros: Iterable[Mapping[str, Any]]) -> str:
        resumen = self.generar_resumen(registros)
        marca = datetime.now().strftime("%Y-%m-%d %H:%M")
        return "\n".join(
            [
                f"REPORTE DE OCUPACIÓN Y CONSUMO ({marca})",
                "-" * 52,
                f"Total reservas:            {resumen.total_reservas}",
                f"Reservas institucionales:  {resumen.reservas_institucionales}",
                f"Reservas externas:         {resumen.reservas_externas}",
                f"Horas reservadas:          {resumen.horas_reservadas:.2f} h",
                f"Horas consumidas reales:   {resumen.horas_consumidas:.2f} h",
                f"Recaudo estimado:          ${resumen.recaudo_estimado_cop:,} COP",
            ]
        )

    def exportar_csv(self, registros: Iterable[Mapping[str, Any]], destino: Path) -> Path:
        lista = list(registros)
        destino.parent.mkdir(parents=True, exist_ok=True)
        campos = [
            "codigo_reserva",
            "escenario",
            "fecha",
            "franja",
            "usuario",
            "tipo_usuario",
            "estado",
            "horas_reservadas",
            "horas_consumidas",
            "valor_cop",
        ]
        with destino.open("w", newline="", encoding="utf-8") as archivo:
            writer = csv.DictWriter(archivo, fieldnames=campos, extrasaction="ignore")
            writer.writeheader()
            for fila in lista:
                writer.writerow(fila)
        return destino
