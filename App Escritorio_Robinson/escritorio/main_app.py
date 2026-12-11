"""
Punto de entrada de la aplicación de escritorio:
Sistema de Reserva de Canchas Deportivas (CUN — Arquitectura de Software).

Integra autenticación institucional/externa, consulta de disponibilidad,
agendamiento, control de consumo, tarifas, reportes y conexión por entorno a DB_Yeison.
"""

from __future__ import annotations

import os
import sys
import uuid
from dataclasses import dataclass, asdict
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


class AplicacionReservasEscritorio:
    """Controlador principal de la interfaz de escritorio."""

    def __init__(self) -> None:
        self.bd = ConexionBD()
        self.tarifas = GestorTarifas()
        self.supervisor = SupervisorAdmin()
        self.reportes = GeneradorReportes()
        self.sesion: SesionUsuario | None = None
        self.reservas: List[ReservaLocal] = []

    def iniciar_sesion(
        self,
        identificacion: str,
        nombre: str,
        tipo_usuario: TipoUsuario,
        es_admin: bool = False,
    ) -> SesionUsuario:
        if not identificacion.strip() or not nombre.strip():
            raise ValueError("Identificación y nombre son obligatorios.")
        self.sesion = SesionUsuario(
            identificacion=identificacion.strip(),
            nombre=nombre.strip(),
            tipo_usuario=tipo_usuario,
            es_admin=es_admin,
        )
        return self.sesion

    def crear_reserva(
        self,
        codigo_escenario: str,
        horas: float,
        franja: FranjaHoraria = FranjaHoraria.DIURNA,
        fecha_reserva: str | None = None,
    ) -> ReservaLocal:
        if self.sesion is None:
            raise RuntimeError("Debe iniciar sesión antes de agendar una cancha.")

        clave = codigo_escenario.strip().upper()
        escenarios = {e.codigo: e for e in self.supervisor.listar_escenarios()}
        if clave not in escenarios:
            raise KeyError(f"Escenario desconocido: {codigo_escenario}")
        if escenarios[clave].estado == EstadoEscenario.MANTENIMIENTO:
            raise RuntimeError("La cancha seleccionada se encuentra en mantenimiento.")

        valor = self.tarifas.calcular_total(
            codigo_escenario=clave,
            tipo_usuario=self.sesion.tipo_usuario,
            horas=horas,
            franja=franja,
        )
        reserva = ReservaLocal(
            codigo_reserva=f"RES-{uuid.uuid4().hex[:6].upper()}",
            escenario=clave,
            fecha=fecha_reserva or date.today().isoformat(),
            franja=franja.value,
            usuario=self.sesion.nombre,
            tipo_usuario=self.sesion.tipo_usuario.value,
            estado="RESERVADA",
            horas_reservadas=horas,
            horas_consumidas=0.0,
            valor_cop=valor,
        )
        self.reservas.append(reserva)
        self.supervisor.cambiar_estado_escenario(
            clave,
            EstadoEscenario.RESERVADA,
            motivo=f"Reserva {reserva.codigo_reserva}",
            es_admin=True,
        )
        return reserva

    def obtener_diagnostico_bd(self) -> tuple[bool, str]:
        return self.bd.probar_conexion()

    def lanzar_interfaz_grafica(self) -> None:
        """Lanza la ventana de escritorio (CustomTkinter si está disponible, o Tkinter estándar)."""
        try:
            import tkinter as tk
            from tkinter import ttk, messagebox
        except ImportError as exc:
            raise RuntimeError("Tkinter no está disponible en esta instalación de Python.") from exc

        root = tk.Tk()
        titulo = os.getenv("APP_INSTITUTION_NAME", "CUN - Sistema de Reserva de Canchas Deportivas")
        root.title(titulo)
        root.geometry("820x520")
        root.configure(bg="#f4f6f8")

        encabezado = tk.Frame(root, bg="#0e7490", height=58)
        encabezado.pack(fill="x")
        tk.Label(
            encabezado,
            text=titulo,
            bg="#0e7490",
            fg="#ffffff",
            font=("Segoe UI", 13, "bold"),
            padx=16,
            pady=14,
        ).pack(side="left")

        estado_ok, mensaje_bd = self.obtener_diagnostico_bd()
        estado_frame = tk.Frame(root, bg="#ecfeff", bd=1, relief="solid")
        estado_frame.pack(fill="x", padx=16, pady=(12, 8))
        tk.Label(
            estado_frame,
            text=f"Estado BD compartida (DB_Yeison): {mensaje_bd}",
            bg="#ecfeff",
            fg="#0f172a" if estado_ok else "#7c2d12",
            font=("Segoe UI", 9),
            padx=10,
            pady=6,
        ).pack(anchor="w")

        contenedor = tk.Frame(root, bg="#f4f6f8")
        contenedor.pack(fill="both", expand=True, padx=16, pady=8)

        columnas = ("codigo", "nombre", "disciplina", "capacidad", "estado")
        tabla = ttk.Treeview(contenedor, columns=columnas, show="headings", height=10)
        for col, texto in [
            ("codigo", "Código"),
            ("nombre", "Escenario Deportivo"),
            ("disciplina", "Disciplina"),
            ("capacidad", "Capacidad"),
            ("estado", "Estado"),
        ]:
            tabla.heading(col, text=texto)
            tabla.column(col, width=150 if col != "nombre" else 220, anchor="w")

        for esc in self.supervisor.listar_escenarios():
            tabla.insert(
                "",
                "end",
                values=(esc.codigo, esc.nombre, esc.disciplina, esc.capacidad, esc.estado.value),
            )
        tabla.pack(fill="both", expand=True)

        acciones = tk.Frame(root, bg="#f4f6f8")
        acciones.pack(fill="x", padx=16, pady=(4, 14))

        def ver_reporte() -> None:
            texto = self.reportes.formatear_reporte_texto(asdict(r) for r in self.reservas)
            messagebox.showinfo("Resumen de Ocupación y Consumo", texto)

        tk.Button(
            acciones,
            text="Resumen Operativo",
            command=ver_reporte,
            bg="#0e7490",
            fg="#ffffff",
            relief="flat",
            padx=14,
            pady=6,
        ).pack(side="right")

        root.mainloop()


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
