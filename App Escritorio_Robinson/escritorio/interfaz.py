"""
Interfaz gráfica moderna (CustomTkinter) de la aplicación de escritorio.

Pantallas:
- Inicio de sesión (usuario institucional / externo, rol administrador opcional).
- Escenarios: tarjetas con disponibilidad en tiempo real; el admin puede bloquear/habilitar.
- Nueva reserva: formulario con resumen y cotización automática.
- Reservas: listado con filtros, cancelación y (admin) check-in / check-out.
- Tarifas (admin): edición en línea del catálogo tarifario.
- Reportes: indicadores, distribución por tipo de usuario y por cancha, exportación CSV.

Toda la lógica está en el controlador `AplicacionReservasEscritorio` (main_app.py).
"""

from __future__ import annotations

import os
import unicodedata
from dataclasses import asdict
from datetime import date, datetime, timedelta
from pathlib import Path
from tkinter import filedialog
from typing import TYPE_CHECKING, Callable

import customtkinter as ctk

from tarifas.gestion_tarifas import FranjaHoraria, TipoUsuario

if TYPE_CHECKING:
    from escritorio.main_app import AplicacionReservasEscritorio


# ----------------------------------------------------------------- paleta
# Alineada con la app web del equipo (verde institucional #2c5f2d, acento #97bc62,
# fondo #f4f6f8, error #c53030), conservando la identidad propia del escritorio:
# menú lateral oscuro, tarjetas redondeadas e insignias de estado.
FONDO = "#F4F6F8"
TARJETA = "#FFFFFF"
BORDE = "#E1E7E2"
TEXTO = "#1F2A23"
TEXTO_SUAVE = "#5F6B64"
PRIMARIO = "#2C5F2D"
PRIMARIO_HOVER = "#1E421F"
PRIMARIO_CLARO = "#E8F5E9"
PRIMARIO_CLARO_HOVER = "#C8E6C9"
ACENTO = "#97BC62"
ACENTO_TEXTO = "#DCEBC8"
ACENTO_TEXTO_CLARO = "#F1F8E9"
LATERAL = "#16241A"
LATERAL_HOVER = "#223527"
LATERAL_BORDE = "#2F4A35"
LATERAL_TEXTO = "#CFDBD1"
LATERAL_TENUE = "#8FA394"
PELIGRO = "#C53030"
PELIGRO_HOVER = "#9B2C2C"
SECUNDARIO = "#E8EDE9"
SECUNDARIO_HOVER = "#D3DCD5"
EXITO_TEXTO = "#2E7D32"

ESTADOS = {
    # estado: (texto, color texto, color fondo)
    "DISPONIBLE": ("Disponible", EXITO_TEXTO, PRIMARIO_CLARO),
    "PENDIENTE": ("Pendiente de pago", "#C2410C", "#FFEDD5"),
    "RESERVADA": ("Reservada", "#B45309", "#FEF3C7"),
    "EN_USO": ("En uso", "#1D4ED8", "#DBEAFE"),
    "MANTENIMIENTO": ("Mantenimiento", PELIGRO, "#FDECEC"),
    "FINALIZADA": ("Finalizada", "#475569", "#E2E8F0"),
    "CANCELADA": ("Cancelada", "#94A3B8", "#F1F5F9"),
}

ICONOS_DISCIPLINA = {
    # palabra clave (sin tildes) dentro del deporte: (icono, fondo)
    "futbol": ("⚽", PRIMARIO_CLARO),
    "baloncesto": ("🏀", "#FFEDD5"),
    "voleibol": ("🏐", "#E0F2FE"),
    "tenis": ("🎾", "#FEF9C3"),
}


# Cuentas de supabase/03_cuentas_prueba.sql: (rótulo, usuario, contraseña).
# Solo se muestran en el inicio de sesión con APP_CUENTAS_PRUEBA=true en el .env.
CUENTAS_PRUEBA = (
    ("Administrador", "admin", "admin"),
    ("Usuario", "user", "user"),
)


def icono_de(disciplina: str) -> tuple[str, str]:
    """Busca el icono por palabra clave: sirve para 'Fútbol', 'Futbol 5' o 'Microfutbol / Baloncesto'."""
    texto = unicodedata.normalize("NFKD", disciplina.lower()).encode("ascii", "ignore").decode()
    for clave, valor in ICONOS_DISCIPLINA.items():
        if clave in texto:
            return valor
    return ("🏟", PRIMARIO_CLARO)


def formato_cop(valor: int) -> str:
    return f"${valor:,.0f}".replace(",", ".")


def iniciales(nombre: str) -> str:
    partes = [p for p in nombre.split() if p]
    return "".join(p[0] for p in partes[:2]).upper() or "?"


class InterfazReservas:
    def __init__(self, app: "AplicacionReservasEscritorio") -> None:
        self.app = app
        self.titulo = os.getenv("APP_INSTITUTION_NAME", "CUN - Sistema de Reserva de Canchas Deportivas")

        ctk.set_appearance_mode("light")
        ctk.set_default_color_theme("green")

        self.root = ctk.CTk(fg_color=FONDO)
        self.root.title(self.titulo)
        self._centrar(self.root, 1180, 720)
        self.root.minsize(1040, 660)

        self.f_titulo = ctk.CTkFont("Segoe UI", 26, "bold")
        self.f_subtitulo = ctk.CTkFont("Segoe UI", 18, "bold")
        self.f_normal = ctk.CTkFont("Segoe UI", 13)
        self.f_negrita = ctk.CTkFont("Segoe UI", 13, "bold")
        self.f_pequena = ctk.CTkFont("Segoe UI", 11)
        self.f_pequena_negrita = ctk.CTkFont("Segoe UI", 11, "bold")
        self.f_dato = ctk.CTkFont("Segoe UI", 28, "bold")
        self.f_icono = ctk.CTkFont("Segoe UI Emoji", 26)

        self.estado_bd = self.app.conectar_bd()
        self.pantalla: ctk.CTkFrame | None = None
        self.pagina_actual = "escenarios"
        self.botones_menu: dict[str, ctk.CTkButton] = {}
        self.filtro_reservas = "Todas"
        self.form = {
            "escenario": None,
            "fecha": date.today().isoformat(),
            "franja": FranjaHoraria.DIURNA.value,
            "horas": 1.0,
            "id_horario": None,
        }
        self.mostrar_login()

    def ejecutar(self) -> None:
        self.root.mainloop()

    # ============================================================ utilidades
    @staticmethod
    def _centrar(ventana, ancho: int, alto: int) -> None:
        ventana.update_idletasks()
        x = max(0, (ventana.winfo_screenwidth() - ancho) // 2)
        y = max(0, (ventana.winfo_screenheight() - alto) // 3)
        ventana.geometry(f"{ancho}x{alto}+{x}+{y}")

    def _nueva_pantalla(self) -> ctk.CTkFrame:
        if self.pantalla is not None:
            self.pantalla.destroy()
        self.pantalla = ctk.CTkFrame(self.root, fg_color=FONDO, corner_radius=0)
        self.pantalla.pack(fill="both", expand=True)
        return self.pantalla

    def _tarjeta(self, padre, **kwargs) -> ctk.CTkFrame:
        return ctk.CTkFrame(padre, fg_color=TARJETA, corner_radius=16, border_width=1, border_color=BORDE, **kwargs)

    def _boton(self, padre, texto: str, comando: Callable, estilo: str = "primario", **kwargs) -> ctk.CTkButton:
        colores = {
            "primario": (PRIMARIO, PRIMARIO_HOVER, "#FFFFFF"),
            "secundario": (SECUNDARIO, SECUNDARIO_HOVER, TEXTO),
            "peligro": (PELIGRO, PELIGRO_HOVER, "#FFFFFF"),
            "suave": (PRIMARIO_CLARO, PRIMARIO_CLARO_HOVER, PRIMARIO_HOVER),
        }[estilo]
        opciones = dict(height=38, corner_radius=10, font=self.f_negrita)
        opciones.update(kwargs)
        return ctk.CTkButton(padre, text=texto, command=comando, fg_color=colores[0], hover_color=colores[1],
                             text_color=colores[2], **opciones)

    def _insignia(self, padre, estado: str) -> ctk.CTkLabel:
        texto, color, fondo = ESTADOS.get(estado, (estado.title(), TEXTO_SUAVE, SECUNDARIO))
        return ctk.CTkLabel(padre, text=f"●  {texto}", text_color=color, fg_color=fondo, corner_radius=12,
                            font=self.f_pequena_negrita, height=26, padx=10)

    def _etiqueta(self, padre, texto: str, suave: bool = False, fuente=None, **kwargs) -> ctk.CTkLabel:
        kwargs.setdefault("text_color", TEXTO_SUAVE if suave else TEXTO)
        return ctk.CTkLabel(padre, text=texto, font=fuente or self.f_normal, **kwargs)

    def _icono_disciplina(self, padre, disciplina: str, tamano: int = 56) -> ctk.CTkLabel:
        icono, fondo = icono_de(disciplina)
        return ctk.CTkLabel(padre, text=icono, font=self.f_icono, fg_color=fondo, corner_radius=14,
                            width=tamano, height=tamano)

    def _segmentos(self, padre, opciones: list[str], seleccion: str, al_cambiar: Callable[[str], None],
                   fondo: str = SECUNDARIO, altura: int = 40) -> ctk.CTkFrame:
        """Selector tipo 'pestañas' con texto oscuro en las opciones no seleccionadas."""
        marco = ctk.CTkFrame(padre, fg_color=fondo, corner_radius=12)
        botones: dict[str, ctk.CTkButton] = {}

        def pintar(valor: str) -> None:
            for v, b in botones.items():
                activo = v == valor
                b.configure(fg_color=PRIMARIO if activo else fondo,
                            hover_color=PRIMARIO_HOVER if activo else SECUNDARIO_HOVER,
                            text_color="#FFFFFF" if activo else TEXTO_SUAVE)

        def click(valor: str) -> None:
            pintar(valor)
            al_cambiar(valor)

        for valor in opciones:
            boton = ctk.CTkButton(marco, text=valor, height=altura - 8, corner_radius=9, font=self.f_negrita,
                                  command=lambda v=valor: click(v))
            boton.pack(side="left", expand=True, fill="x", padx=4, pady=4)
            botones[valor] = boton
        pintar(seleccion)
        return marco

    def _escenario(self, codigo: str):
        return next((e for e in self.app.supervisor.listar_escenarios() if e.codigo == codigo), None)

    # ------------------------------------------------------ notificaciones
    def notificar(self, mensaje: str, error: bool = False) -> None:
        color = PELIGRO if error else PRIMARIO
        aviso = ctk.CTkFrame(self.root, fg_color=TARJETA, corner_radius=12, border_width=1, border_color=BORDE)
        franja = ctk.CTkFrame(aviso, fg_color=color, width=5, height=22, corner_radius=3)
        franja.pack(side="left", padx=(12, 0), pady=12)
        ctk.CTkLabel(aviso, text=("✕  " if error else "✓  ") + mensaje, text_color=TEXTO, font=self.f_normal,
                     wraplength=360, justify="left").pack(side="left", padx=(10, 18), pady=12)
        aviso.place(relx=1.0, rely=1.0, x=-24, y=-24, anchor="se")
        aviso.lift()
        self.root.after(3200, lambda: aviso.winfo_exists() and aviso.destroy())

    def _accion(self, accion: Callable, mensaje_ok: str | Callable | None = None) -> bool:
        """Ejecuta una acción del controlador; muestra el resultado como notificación."""
        try:
            resultado = accion()
        except (ValueError, KeyError, RuntimeError, PermissionError) as exc:
            self.notificar(str(exc.args[0] if exc.args else exc), error=True)
            return False
        self.mostrar_pagina(self.pagina_actual)
        if mensaje_ok:
            self.notificar(mensaje_ok(resultado) if callable(mensaje_ok) else mensaje_ok)
        return True

    # -------------------------------------------------------------- diálogos
    def _dialogo(self, titulo: str, ancho: int = 420, alto: int = 260) -> ctk.CTkToplevel:
        ventana = ctk.CTkToplevel(self.root, fg_color=TARJETA)
        ventana.title(titulo)
        ventana.resizable(False, False)
        ventana.transient(self.root)
        self.root.update_idletasks()
        x = self.root.winfo_rootx() + (self.root.winfo_width() - ancho) // 2
        y = self.root.winfo_rooty() + (self.root.winfo_height() - alto) // 2
        ventana.geometry(f"{ancho}x{alto}+{x}+{y}")
        ventana.after(150, lambda: (ventana.winfo_exists() and ventana.grab_set(), ventana.focus_force()))
        return ventana

    def confirmar(self, titulo: str, mensaje: str, texto_ok: str, al_confirmar: Callable, peligro: bool = False) -> None:
        ventana = self._dialogo(titulo, 420, 210)
        cuerpo = ctk.CTkFrame(ventana, fg_color="transparent")
        cuerpo.pack(fill="both", expand=True, padx=26, pady=22)
        self._etiqueta(cuerpo, titulo, fuente=self.f_subtitulo).pack(anchor="w")
        self._etiqueta(cuerpo, mensaje, suave=True, wraplength=360, justify="left").pack(anchor="w", pady=(8, 0))
        botones = ctk.CTkFrame(cuerpo, fg_color="transparent")
        botones.pack(side="bottom", fill="x")

        def ok() -> None:
            ventana.destroy()
            al_confirmar()

        self._boton(botones, texto_ok, ok, "peligro" if peligro else "primario", width=130).pack(side="right")
        self._boton(botones, "Volver", ventana.destroy, "secundario", width=100).pack(side="right", padx=10)

    def pedir_datos(self, titulo: str, descripcion: str, campos: list[tuple[str, str, str]],
                    texto_ok: str, al_confirmar: Callable[[dict[str, str]], bool]) -> None:
        """Diálogo con campos de texto. `campos` = [(clave, etiqueta, valor_inicial)]."""
        alto = 190 + 72 * len(campos)
        ventana = self._dialogo(titulo, 440, alto)
        cuerpo = ctk.CTkFrame(ventana, fg_color="transparent")
        cuerpo.pack(fill="both", expand=True, padx=26, pady=22)
        self._etiqueta(cuerpo, titulo, fuente=self.f_subtitulo).pack(anchor="w")
        self._etiqueta(cuerpo, descripcion, suave=True, wraplength=380, justify="left").pack(anchor="w", pady=(4, 10))

        entradas: dict[str, ctk.CTkEntry] = {}
        for clave, etiqueta, inicial in campos:
            self._etiqueta(cuerpo, etiqueta, fuente=self.f_pequena_negrita).pack(anchor="w", pady=(6, 2))
            entrada = ctk.CTkEntry(cuerpo, height=38, corner_radius=10, border_color=BORDE, font=self.f_normal)
            entrada.insert(0, inicial)
            entrada.pack(fill="x")
            entradas[clave] = entrada

        error = ctk.CTkLabel(cuerpo, text="", text_color=PELIGRO, font=self.f_pequena)
        error.pack(anchor="w", pady=(6, 0))
        botones = ctk.CTkFrame(cuerpo, fg_color="transparent")
        botones.pack(side="bottom", fill="x")

        def ok(_e=None) -> None:
            try:
                if al_confirmar({k: e.get() for k, e in entradas.items()}):
                    ventana.destroy()
            except (ValueError, KeyError, RuntimeError, PermissionError) as exc:
                error.configure(text=str(exc.args[0] if exc.args else exc))

        self._boton(botones, texto_ok, ok, width=130).pack(side="right")
        self._boton(botones, "Volver", ventana.destroy, "secundario", width=100).pack(side="right", padx=10)
        ventana.bind("<Return>", ok)
        if entradas:
            ventana.after(200, lambda: next(iter(entradas.values())).focus_set())

    # ================================================================= login
    def mostrar_login(self) -> None:
        pantalla = self._nueva_pantalla()
        pantalla.grid_columnconfigure(0, weight=5, uniform="l")
        pantalla.grid_columnconfigure(1, weight=6, uniform="l")
        pantalla.grid_rowconfigure(0, weight=1)

        # Panel de marca
        marca = ctk.CTkFrame(pantalla, fg_color=PRIMARIO, corner_radius=0)
        marca.grid(row=0, column=0, sticky="nsew")
        interior = ctk.CTkFrame(marca, fg_color="transparent")
        interior.place(relx=0.5, rely=0.5, anchor="center")
        ctk.CTkLabel(interior, text="⚽", font=ctk.CTkFont("Segoe UI Emoji", 46), fg_color=ACENTO,
                     corner_radius=24, width=96, height=96).pack(anchor="w")
        ctk.CTkLabel(interior, text="Reserva de\nCanchas", font=ctk.CTkFont("Segoe UI", 38, "bold"),
                     text_color="#FFFFFF", justify="left").pack(anchor="w", pady=(24, 6))
        ctk.CTkLabel(interior, text="Sistema de escenarios deportivos · CUN", font=self.f_normal,
                     text_color=ACENTO_TEXTO).pack(anchor="w")
        for texto in ("Consulta la disponibilidad en tiempo real",
                      "Agenda tu cancha en segundos",
                      "Tarifas preferenciales para la comunidad"):
            fila = ctk.CTkFrame(interior, fg_color="transparent")
            fila.pack(anchor="w", pady=(18 if texto.startswith("Consulta") else 8, 0))
            ctk.CTkLabel(fila, text="✓", width=26, height=26, corner_radius=13, fg_color=ACENTO,
                         text_color="#FFFFFF", font=self.f_negrita).pack(side="left")
            ctk.CTkLabel(fila, text=texto, text_color=ACENTO_TEXTO_CLARO, font=self.f_normal).pack(side="left", padx=12)

        # Formulario
        lado = ctk.CTkFrame(pantalla, fg_color=FONDO, corner_radius=0)
        lado.grid(row=0, column=1, sticky="nsew")
        tarjeta = self._tarjeta(lado, width=420)
        tarjeta.place(relx=0.5, rely=0.5, anchor="center")
        cuerpo = ctk.CTkFrame(tarjeta, fg_color="transparent")
        cuerpo.pack(padx=40, pady=36)

        self._etiqueta(cuerpo, "Bienvenido 👋", fuente=self.f_titulo).pack(anchor="w")
        if self.app.modo_bd:
            self._formulario_login_bd(cuerpo)
            return
        self._etiqueta(cuerpo, "Ingresa tus datos para continuar", suave=True).pack(anchor="w", pady=(2, 20))

        tipo_var = ctk.StringVar(value="Institucional")
        etiqueta_id = self._etiqueta(cuerpo, "Código o correo institucional", fuente=self.f_pequena_negrita)

        def al_cambiar_tipo(valor: str) -> None:
            institucional = valor == "Institucional"
            etiqueta_id.configure(text="Código o correo institucional" if institucional else "Documento de identidad")
            entrada_id.configure(placeholder_text="ej. 20231234 o nombre@cun.edu.co" if institucional
                                 else "ej. 1012345678")

        self._segmentos(cuerpo, ["Institucional", "Externo"], "Institucional",
                        lambda v: (tipo_var.set(v), al_cambiar_tipo(v))).pack(fill="x", pady=(0, 18))

        etiqueta_id.pack(anchor="w", pady=(0, 4))
        entrada_id = ctk.CTkEntry(cuerpo, height=42, corner_radius=10, border_color=BORDE, font=self.f_normal,
                                  placeholder_text="ej. 20231234 o nombre@cun.edu.co", width=340)
        entrada_id.pack(fill="x", pady=(0, 14))

        self._etiqueta(cuerpo, "Nombre completo", fuente=self.f_pequena_negrita).pack(anchor="w", pady=(0, 4))
        entrada_nombre = ctk.CTkEntry(cuerpo, height=42, corner_radius=10, border_color=BORDE, font=self.f_normal,
                                      placeholder_text="ej. Laura Gómez")
        entrada_nombre.pack(fill="x", pady=(0, 16))

        admin_var = ctk.BooleanVar(value=False)
        pin_requerido = bool(os.getenv("APP_ADMIN_PIN", "").strip())
        entrada_pin = ctk.CTkEntry(cuerpo, height=42, corner_radius=10, border_color=BORDE, font=self.f_normal,
                                   placeholder_text="PIN de administrador", show="•")
        boton_entrar = self._boton(cuerpo, "Ingresar  →", lambda: entrar(), height=46)

        def al_cambiar_admin() -> None:
            if admin_var.get() and pin_requerido:
                entrada_pin.pack(fill="x", pady=(0, 14), before=boton_entrar)
            else:
                entrada_pin.pack_forget()

        ctk.CTkSwitch(cuerpo, text="Ingresar como administrador", variable=admin_var, command=al_cambiar_admin,
                      progress_color=PRIMARIO, font=self.f_normal, text_color=TEXTO).pack(anchor="w", pady=(0, 18))

        boton_entrar.pack(fill="x")
        error = ctk.CTkLabel(cuerpo, text="", text_color=PELIGRO, font=self.f_pequena)
        error.pack(anchor="w", pady=(10, 0))

        def entrar(_e=None) -> None:
            try:
                self.app.iniciar_sesion(
                    entrada_id.get(), entrada_nombre.get(),
                    TipoUsuario.INSTITUCIONAL if tipo_var.get() == "Institucional" else TipoUsuario.EXTERNO,
                    es_admin=admin_var.get(), pin_admin=entrada_pin.get(),
                )
            except (ValueError, PermissionError) as exc:
                error.configure(text=str(exc))
                return
            self.root.unbind("<Return>")
            self.mostrar_principal()

        self.root.bind("<Return>", entrar)
        self.root.after(100, lambda: entrada_id.winfo_exists() and entrada_id.focus_set())

    def _formulario_login_bd(self, cuerpo) -> None:
        """Ingreso con una cuenta de la tabla `usuarios` de sircd."""
        con_prueba = os.getenv("APP_CUENTAS_PRUEBA", "").strip().lower() == "true"
        self._etiqueta(cuerpo, "Ingresa con tu cuenta o elige una de prueba" if con_prueba
                       else "Usa la misma cuenta de la app web", suave=True).pack(anchor="w", pady=(2, 20))

        self._etiqueta(cuerpo, "Correo o código de usuario", fuente=self.f_pequena_negrita).pack(anchor="w", pady=(0, 4))
        entrada_id = ctk.CTkEntry(cuerpo, height=42, corner_radius=10, border_color=BORDE, font=self.f_normal,
                                  placeholder_text="ej. nombre@correo.com o USR-202601", width=340)
        entrada_id.pack(fill="x", pady=(0, 14))

        self._etiqueta(cuerpo, "Contraseña", fuente=self.f_pequena_negrita).pack(anchor="w", pady=(0, 4))
        entrada_clave = ctk.CTkEntry(cuerpo, height=42, corner_radius=10, border_color=BORDE, font=self.f_normal,
                                     placeholder_text="Tu contraseña", show="•")
        entrada_clave.pack(fill="x", pady=(0, 20))

        self._boton(cuerpo, "Ingresar  →", lambda: entrar(), height=46).pack(fill="x")
        error = ctk.CTkLabel(cuerpo, text="", text_color=PELIGRO, font=self.f_pequena, wraplength=340,
                             justify="left")
        error.pack(anchor="w", pady=(10, 0))
        self._etiqueta(cuerpo, "●  Conectado a la base de datos compartida", fuente=self.f_pequena,
                       text_color=EXITO_TEXTO).pack(anchor="w", pady=(6, 0))
        if con_prueba:
            self._cuentas_prueba(cuerpo, entrada_id, entrada_clave, error)
        else:
            self._etiqueta(cuerpo, "¿No tienes cuenta? Regístrate en la app web.", suave=True,
                           fuente=self.f_pequena).pack(anchor="w")

        def entrar(_e=None) -> None:
            try:
                self.app.iniciar_sesion_bd(entrada_id.get(), entrada_clave.get())
            except (ValueError, PermissionError, RuntimeError) as exc:
                error.configure(text=str(exc))
                return
            self.root.unbind("<Return>")
            self.mostrar_principal()

        self.root.bind("<Return>", entrar)
        self.root.after(100, lambda: entrada_id.winfo_exists() and entrada_id.focus_set())

    def _cuentas_prueba(self, cuerpo, entrada_id, entrada_clave, error) -> None:
        """Botones que rellenan el usuario y la contraseña de una cuenta de prueba."""
        def rellenar(usuario: str, clave: str) -> None:
            for entrada, valor in ((entrada_id, usuario), (entrada_clave, clave)):
                entrada.delete(0, "end")
                entrada.insert(0, valor)
            error.configure(text="")
            entrada_clave.focus_set()

        self._etiqueta(cuerpo, "Cuentas de prueba · clic para rellenar", fuente=self.f_pequena_negrita).pack(
            anchor="w", pady=(16, 6))
        fila = ctk.CTkFrame(cuerpo, fg_color="transparent")
        fila.pack(fill="x")
        for i, (rotulo, usuario, clave) in enumerate(CUENTAS_PRUEBA):
            fila.grid_columnconfigure(i, weight=1, uniform="cuentas")
            ctk.CTkButton(
                fila, text=f"{rotulo}\n{usuario} / {clave}", height=54, corner_radius=10, font=self.f_pequena_negrita,
                fg_color=PRIMARIO_CLARO, hover_color=PRIMARIO_CLARO_HOVER, text_color=PRIMARIO,
                command=lambda u=usuario, c=clave: rellenar(u, c),
            ).grid(row=0, column=i, sticky="ew", padx=(0, 5) if i == 0 else (5, 0))

    def cerrar_sesion(self) -> None:
        self.app.cerrar_sesion()
        self.pagina_actual = "escenarios"
        self.mostrar_login()

    # ============================================================ principal
    def mostrar_principal(self) -> None:
        pantalla = self._nueva_pantalla()
        sesion = self.app.sesion
        assert sesion is not None

        # Menú lateral
        lateral = ctk.CTkFrame(pantalla, fg_color=LATERAL, corner_radius=0, width=240)
        lateral.pack(side="left", fill="y")
        lateral.pack_propagate(False)

        logo = ctk.CTkFrame(lateral, fg_color="transparent")
        logo.pack(fill="x", padx=20, pady=(26, 30))
        ctk.CTkLabel(logo, text="⚽", font=ctk.CTkFont("Segoe UI Emoji", 20), fg_color=PRIMARIO, corner_radius=10,
                     width=40, height=40).pack(side="left")
        textos = ctk.CTkFrame(logo, fg_color="transparent")
        textos.pack(side="left", padx=12)
        ctk.CTkLabel(textos, text="CanchasCUN", font=ctk.CTkFont("Segoe UI", 16, "bold"),
                     text_color="#FFFFFF").pack(anchor="w")
        ctk.CTkLabel(textos, text="Reservas deportivas", font=self.f_pequena, text_color=LATERAL_TENUE).pack(anchor="w")

        ctk.CTkLabel(lateral, text="MENÚ", font=self.f_pequena_negrita, text_color=LATERAL_TENUE).pack(
            anchor="w", padx=24, pady=(0, 6))
        opciones = [
            ("escenarios", "🏟   Escenarios"),
            ("reservar", "＋   Nueva reserva"),
            ("reservas", "🗓   Reservas" if sesion.es_admin else "🗓   Mis reservas"),
        ]
        if sesion.es_admin:
            opciones.append(("tarifas", "💲   Tarifas"))
        opciones.append(("reportes", "📊   Reportes"))
        self.botones_menu = {}
        for clave, texto in opciones:
            boton = ctk.CTkButton(lateral, text=texto, anchor="w", height=42, corner_radius=10,
                                  font=self.f_negrita, fg_color="transparent", hover_color=LATERAL_HOVER,
                                  text_color=LATERAL_TEXTO, command=lambda c=clave: self.mostrar_pagina(c))
            boton.pack(fill="x", padx=14, pady=2)
            self.botones_menu[clave] = boton

        # Usuario
        usuario = ctk.CTkFrame(lateral, fg_color=LATERAL_HOVER, corner_radius=14)
        usuario.pack(side="bottom", fill="x", padx=14, pady=18)
        fila = ctk.CTkFrame(usuario, fg_color="transparent")
        fila.pack(fill="x", padx=12, pady=(12, 8))
        ctk.CTkLabel(fila, text=iniciales(sesion.nombre), width=40, height=40, corner_radius=20,
                     fg_color=PRIMARIO, text_color="#FFFFFF", font=self.f_negrita).pack(side="left")
        datos = ctk.CTkFrame(fila, fg_color="transparent")
        datos.pack(side="left", padx=10, fill="x", expand=True)
        nombre = sesion.nombre if len(sesion.nombre) <= 15 else sesion.nombre[:14].rstrip() + "…"
        ctk.CTkLabel(datos, text=nombre, text_color="#FFFFFF", font=self.f_negrita).pack(anchor="w")
        rol = "Administrador" if sesion.es_admin else sesion.tipo_usuario.value.title()
        ctk.CTkLabel(datos, text=rol, text_color=LATERAL_TENUE, font=self.f_pequena).pack(anchor="w")
        ctk.CTkButton(usuario, text="Cerrar sesión", height=32, corner_radius=8, font=self.f_pequena_negrita,
                      fg_color="transparent", border_width=1, border_color=LATERAL_BORDE, hover_color=LATERAL_BORDE,
                      text_color=LATERAL_TEXTO, command=self.cerrar_sesion).pack(fill="x", padx=12, pady=(0, 12))

        # Contenido
        derecha = ctk.CTkFrame(pantalla, fg_color=FONDO, corner_radius=0)
        derecha.pack(side="left", fill="both", expand=True)

        cabecera = ctk.CTkFrame(derecha, fg_color="transparent")
        cabecera.pack(fill="x", padx=32, pady=(26, 0))
        textos = ctk.CTkFrame(cabecera, fg_color="transparent")
        textos.pack(side="left")
        self.lbl_titulo = self._etiqueta(textos, "", fuente=self.f_titulo)
        self.lbl_titulo.pack(anchor="w")
        self.lbl_subtitulo = self._etiqueta(textos, "", suave=True)
        self.lbl_subtitulo.pack(anchor="w")

        ok, mensaje = self.estado_bd
        ctk.CTkLabel(
            cabecera,
            text=("●  Conectado a la base de datos (sircd)" if ok else "●  Modo local (sin base de datos)"),
            text_color=EXITO_TEXTO if ok else "#B45309", fg_color=PRIMARIO_CLARO if ok else "#FEF3C7",
            corner_radius=14, height=30, padx=12, font=self.f_pequena_negrita,
        ).pack(side="right")

        self.area = ctk.CTkScrollableFrame(derecha, fg_color=FONDO, corner_radius=0,
                                           scrollbar_button_color=SECUNDARIO_HOVER)
        self.area.pack(fill="both", expand=True, padx=18, pady=(14, 14))
        self.mostrar_pagina(self.pagina_actual)

    def mostrar_pagina(self, clave: str) -> None:
        if self.app.sesion is None:
            return
        if clave not in self.botones_menu:
            clave = "escenarios"
        self.pagina_actual = clave
        try:
            self.app.refrescar()
        except RuntimeError as exc:
            self.notificar(str(exc), error=True)
        for c, boton in self.botones_menu.items():
            activo = c == clave
            boton.configure(fg_color=PRIMARIO if activo else "transparent",
                            hover_color=PRIMARIO_HOVER if activo else LATERAL_HOVER,
                            text_color="#FFFFFF" if activo else LATERAL_TEXTO)
        for hijo in self.area.winfo_children():
            hijo.destroy()
        self.area._parent_canvas.yview_moveto(0)
        {
            "escenarios": self._pagina_escenarios,
            "reservar": self._pagina_reservar,
            "reservas": self._pagina_reservas,
            "tarifas": self._pagina_tarifas,
            "reportes": self._pagina_reportes,
        }[clave]()

    def _encabezar(self, titulo: str, subtitulo: str) -> None:
        self.lbl_titulo.configure(text=titulo)
        self.lbl_subtitulo.configure(text=subtitulo)

    def _tarjeta_dato(self, padre, titulo: str, valor: str, color: str, fondo: str) -> ctk.CTkFrame:
        tarjeta = self._tarjeta(padre)
        cuerpo = ctk.CTkFrame(tarjeta, fg_color="transparent")
        cuerpo.pack(fill="both", expand=True, padx=18, pady=16)
        cabeza = ctk.CTkFrame(cuerpo, fg_color="transparent")
        cabeza.pack(fill="x")
        ctk.CTkFrame(cabeza, width=10, height=10, corner_radius=5, fg_color=color).pack(side="left")
        self._etiqueta(cabeza, titulo, suave=True, fuente=self.f_pequena_negrita).pack(side="left", padx=8)
        ctk.CTkLabel(cuerpo, text=valor, font=self.f_dato, text_color=TEXTO).pack(anchor="w", pady=(6, 0))
        ctk.CTkFrame(cuerpo, height=4, corner_radius=2, fg_color=fondo).pack(fill="x", pady=(8, 0))
        return tarjeta

    def _cuadricula(self, padre, columnas: int) -> ctk.CTkFrame:
        marco = ctk.CTkFrame(padre, fg_color="transparent")
        for i in range(columnas):
            marco.grid_columnconfigure(i, weight=1, uniform="c")
        return marco

    # ============================================================ escenarios
    def _pagina_escenarios(self) -> None:
        self._encabezar("Escenarios deportivos", "Disponibilidad de las canchas en tiempo real")
        escenarios = self.app.supervisor.listar_escenarios()
        es_admin = bool(self.app.sesion and self.app.sesion.es_admin)

        datos = self._cuadricula(self.area, 4)
        datos.pack(fill="x", padx=14, pady=(4, 10))
        for i, estado in enumerate(("DISPONIBLE", "RESERVADA", "EN_USO", "MANTENIMIENTO")):
            texto, color, fondo = ESTADOS[estado]
            total = sum(1 for e in escenarios if e.estado.value == estado)
            self._tarjeta_dato(datos, texto, str(total), color, fondo).grid(row=0, column=i, sticky="nsew",
                                                                            padx=6, pady=6)

        cuadricula = self._cuadricula(self.area, 2)
        cuadricula.pack(fill="x", padx=14)
        for i, esc in enumerate(escenarios):
            tarjeta = self._tarjeta(cuadricula)
            tarjeta.grid(row=i // 2, column=i % 2, sticky="nsew", padx=6, pady=6)
            cuerpo = ctk.CTkFrame(tarjeta, fg_color="transparent")
            cuerpo.pack(fill="both", expand=True, padx=20, pady=18)

            arriba = ctk.CTkFrame(cuerpo, fg_color="transparent")
            arriba.pack(fill="x")
            self._icono_disciplina(arriba, esc.disciplina).pack(side="left")
            info = ctk.CTkFrame(arriba, fg_color="transparent")
            info.pack(side="left", padx=14, fill="x", expand=True)
            self._etiqueta(info, esc.nombre, fuente=self.f_subtitulo, anchor="w").pack(anchor="w", fill="x")
            linea = ctk.CTkFrame(info, fg_color="transparent")
            linea.pack(anchor="w", fill="x", pady=(4, 0))
            self._insignia(linea, esc.estado.value).pack(side="left")
            detalle = esc.disciplina + (f" · {esc.capacidad} personas" if esc.capacidad else "")
            self._etiqueta(linea, detalle, suave=True, fuente=self.f_pequena).pack(side="left", padx=10)

            regla = self.app.tarifas.catalogo().get(esc.codigo)
            if regla is not None:
                precios = ctk.CTkFrame(cuerpo, fg_color=FONDO, corner_radius=10)
                precios.pack(fill="x", pady=(16, 0))
                for j, (titulo, valor) in enumerate((("Institucional", regla.tarifa_institucional_hora),
                                                     ("Externo", regla.tarifa_externo_hora))):
                    celda = ctk.CTkFrame(precios, fg_color="transparent")
                    celda.pack(side="left", expand=True, fill="x", padx=14, pady=10)
                    self._etiqueta(celda, titulo, suave=True, fuente=self.f_pequena).pack(anchor="w")
                    texto = "Gratis" if valor == 0 else f"{formato_cop(valor)} / h"
                    self._etiqueta(celda, texto, fuente=self.f_negrita).pack(anchor="w")

            nota = esc.motivo_estado
            if not nota and self.app.modo_bd:
                nota = (self.app._canchas_bd.get(esc.codigo, {}).get("restricciones") or "").strip()
            if nota:
                self._etiqueta(cuerpo, f"ℹ  {nota}", suave=True, fuente=self.f_pequena,
                               wraplength=380, justify="left").pack(anchor="w", pady=(10, 0))

            acciones = ctk.CTkFrame(cuerpo, fg_color="transparent")
            acciones.pack(fill="x", pady=(14, 0))
            en_mantenimiento = esc.estado.value == "MANTENIMIENTO"
            reservar = self._boton(acciones, "Reservar", lambda c=esc.codigo: self._ir_a_reservar(c))
            reservar.pack(side="left", fill="x", expand=True)
            if en_mantenimiento:
                reservar.configure(state="disabled", fg_color=SECUNDARIO, text_color_disabled=TEXTO_SUAVE)
            if es_admin:
                if en_mantenimiento:
                    self._boton(acciones, "Habilitar", lambda c=esc.codigo: self._habilitar(c), "suave",
                                width=120).pack(side="left", padx=(10, 0))
                else:
                    self._boton(acciones, "Bloquear", lambda c=esc.codigo: self._bloquear(c), "secundario",
                                width=120).pack(side="left", padx=(10, 0))

    def _ir_a_reservar(self, codigo: str) -> None:
        self.form["escenario"] = codigo
        self.mostrar_pagina("reservar")

    def _bloquear(self, codigo: str) -> None:
        def guardar(valores: dict[str, str]) -> bool:
            self.app.bloquear_escenario(codigo, valores["motivo"].strip())
            self.mostrar_pagina(self.pagina_actual)
            self.notificar(f"{codigo} bloqueada por mantenimiento.")
            return True

        self.pedir_datos("Bloquear cancha", f"La cancha {codigo} quedará fuera de servicio hasta que la habilites.",
                         [("motivo", "Motivo", "Mantenimiento preventivo")], "Bloquear", guardar)

    def _habilitar(self, codigo: str) -> None:
        self._accion(lambda: self.app.habilitar_escenario(codigo), f"{codigo} habilitada nuevamente.")

    # ========================================================= nueva reserva
    def _pagina_reservar(self) -> None:
        modo_bd = self.app.modo_bd
        self._encabezar("Nueva reserva", "Elige la cancha, el día y el horario" if modo_bd
                        else "Elige la cancha, el día y la duración")
        escenarios = [e for e in self.app.supervisor.listar_escenarios()]
        nombres = {e.codigo: e.nombre for e in escenarios}
        if self.form["escenario"] not in nombres:
            self.form["escenario"] = escenarios[0].codigo if escenarios else None

        cuadricula = ctk.CTkFrame(self.area, fg_color="transparent")
        cuadricula.pack(fill="x", padx=14, pady=4)
        cuadricula.grid_columnconfigure(0, weight=3, uniform="r")
        cuadricula.grid_columnconfigure(1, weight=2, uniform="r")

        # --- formulario
        tarjeta = self._tarjeta(cuadricula)
        tarjeta.grid(row=0, column=0, sticky="nsew", padx=6, pady=6)
        cuerpo = ctk.CTkFrame(tarjeta, fg_color="transparent")
        cuerpo.pack(fill="both", expand=True, padx=26, pady=24)

        def seccion(texto: str) -> None:
            self._etiqueta(cuerpo, texto, fuente=self.f_pequena_negrita).pack(anchor="w", pady=(14, 8))

        seccion("1.  Cancha")
        canchas = ctk.CTkFrame(cuerpo, fg_color="transparent")
        canchas.pack(fill="x")
        canchas.grid_columnconfigure((0, 1), weight=1, uniform="k")
        self._botones_cancha: dict[str, ctk.CTkButton] = {}
        for i, esc in enumerate(escenarios):
            icono = icono_de(esc.disciplina)[0]
            boton = ctk.CTkButton(canchas, text=f"{icono}  {esc.nombre}", anchor="w", height=48, corner_radius=12,
                                  font=self.f_negrita, border_width=2,
                                  command=lambda c=esc.codigo: seleccionar_cancha(c))
            boton.grid(row=i // 2, column=i % 2, sticky="ew", padx=4, pady=4)
            if esc.estado.value == "MANTENIMIENTO":
                boton.configure(state="disabled", text=f"🔧  {esc.nombre}\nen mantenimiento",
                                text_color_disabled=TEXTO_SUAVE)
            self._botones_cancha[esc.codigo] = boton

        seccion("2.  Fecha")
        fila_fecha = ctk.CTkFrame(cuerpo, fg_color="transparent")
        fila_fecha.pack(fill="x")
        entrada_fecha = ctk.CTkEntry(fila_fecha, height=40, corner_radius=10, border_color=BORDE, width=160,
                                     font=self.f_normal, placeholder_text="AAAA-MM-DD")
        entrada_fecha.insert(0, self.form["fecha"])
        entrada_fecha.pack(side="left")
        hoy = date.today()
        self._chips_fecha: dict[str, ctk.CTkButton] = {}
        for texto, dia in (("Hoy", hoy), ("Mañana", hoy + timedelta(days=1)), ("Pasado mañana", hoy + timedelta(days=2))):
            chip = ctk.CTkButton(fila_fecha, text=texto, height=34, corner_radius=17, font=self.f_pequena_negrita,
                                 width=60, command=lambda d=dia: poner_fecha(d.isoformat()))
            chip.pack(side="left", padx=(10, 0))
            self._chips_fecha[dia.isoformat()] = chip

        lbl_horas = None
        marco_horarios = None
        if modo_bd:
            seccion("3.  Horario")
            marco_horarios = ctk.CTkFrame(cuerpo, fg_color="transparent")
            marco_horarios.pack(fill="x")
            for col in range(3):
                marco_horarios.grid_columnconfigure(col, weight=1, uniform="h")
            self._etiqueta(cuerpo, "Horarios definidos por la administración para cada cancha.", suave=True,
                           fuente=self.f_pequena).pack(anchor="w", pady=(6, 0))
        else:
            seccion("3.  Franja horaria")
            self._segmentos(
                cuerpo, ["☀  Diurna", "🌙  Nocturna"],
                "☀  Diurna" if self.form["franja"] == "DIURNA" else "🌙  Nocturna",
                lambda v: (self.form.update(franja="DIURNA" if "Diurna" in v else "NOCTURNA"), actualizar()),
            ).pack(fill="x")
            self._etiqueta(cuerpo, "La franja nocturna tiene recargo para tarifas pagas.", suave=True,
                           fuente=self.f_pequena).pack(anchor="w", pady=(4, 0))

            seccion("4.  Duración")
            fila_horas = ctk.CTkFrame(cuerpo, fg_color="transparent")
            fila_horas.pack(anchor="w")
            self._boton(fila_horas, "−", lambda: cambiar_horas(-0.5), "secundario", width=42, height=42,
                        font=ctk.CTkFont("Segoe UI", 18, "bold")).pack(side="left")
            lbl_horas = ctk.CTkLabel(fila_horas, text="", width=110, font=self.f_subtitulo, text_color=TEXTO)
            lbl_horas.pack(side="left")
            self._boton(fila_horas, "+", lambda: cambiar_horas(0.5), "secundario", width=42, height=42,
                        font=ctk.CTkFont("Segoe UI", 18, "bold")).pack(side="left")

        # --- resumen
        resumen = self._tarjeta(cuadricula)
        resumen.grid(row=0, column=1, sticky="nsew", padx=6, pady=6)
        rcuerpo = ctk.CTkFrame(resumen, fg_color="transparent")
        rcuerpo.pack(fill="both", expand=True, padx=24, pady=24)
        self._etiqueta(rcuerpo, "Resumen", fuente=self.f_subtitulo).pack(anchor="w", pady=(0, 14))

        if modo_bd:
            filas = (("cancha", "Cancha"), ("fecha", "Fecha"), ("horario", "Horario"), ("horas", "Duración"),
                     ("tarifa", "Valor base"), ("descuento", "Descuento"), ("usuario", "Tipo de usuario"))
        else:
            filas = (("cancha", "Cancha"), ("fecha", "Fecha"), ("franja", "Franja"),
                     ("horas", "Duración"), ("tarifa", "Tarifa por hora"), ("usuario", "Tipo de usuario"))
        filas_resumen: dict[str, ctk.CTkLabel] = {}
        for clave, titulo in filas:
            fila = ctk.CTkFrame(rcuerpo, fg_color="transparent")
            fila.pack(fill="x", pady=5)
            self._etiqueta(fila, titulo, suave=True).pack(side="left")
            valor = self._etiqueta(fila, "", fuente=self.f_negrita)
            valor.pack(side="right")
            filas_resumen[clave] = valor

        ctk.CTkFrame(rcuerpo, height=1, fg_color=BORDE).pack(fill="x", pady=16)
        total_fila = ctk.CTkFrame(rcuerpo, fg_color="transparent")
        total_fila.pack(fill="x")
        self._etiqueta(total_fila, "Total", fuente=self.f_subtitulo).pack(side="left")
        lbl_total = ctk.CTkLabel(total_fila, text="", font=self.f_dato, text_color=PRIMARIO)
        lbl_total.pack(side="right")
        lbl_aviso = ctk.CTkLabel(rcuerpo, text="", text_color=PELIGRO, font=self.f_pequena, wraplength=300,
                                 justify="left")
        lbl_aviso.pack(anchor="w", pady=(10, 0))
        self._boton(rcuerpo, "Confirmar reserva", lambda: confirmar(), height=48).pack(fill="x", side="bottom")

        # --- comportamiento
        estado_ui = {"clave_horarios": None, "horarios": []}

        def pintar_seleccion() -> None:
            for codigo, boton in self._botones_cancha.items():
                activo = codigo == self.form["escenario"]
                boton.configure(fg_color=PRIMARIO_CLARO if activo else TARJETA,
                                border_color=PRIMARIO if activo else BORDE,
                                text_color=PRIMARIO_HOVER if activo else TEXTO,
                                hover_color=PRIMARIO_CLARO if activo else FONDO)
            for dia, chip in self._chips_fecha.items():
                activo = dia == self.form["fecha"]
                chip.configure(fg_color=PRIMARIO if activo else SECUNDARIO,
                               hover_color=PRIMARIO_HOVER if activo else SECUNDARIO_HOVER,
                               text_color="#FFFFFF" if activo else TEXTO)

        def pintar_horarios() -> None:
            """Vuelve a consultar los horarios solo si cambió la cancha o la fecha."""
            codigo, fecha = self.form["escenario"], self.form["fecha"]
            clave = (codigo, fecha)
            if clave != estado_ui["clave_horarios"]:
                estado_ui["clave_horarios"] = clave
                try:
                    date.fromisoformat(fecha)
                    estado_ui["horarios"] = self.app.horarios_de_cancha(codigo or "", fecha)
                except ValueError:
                    estado_ui["horarios"] = []
                except RuntimeError as exc:
                    estado_ui["horarios"] = []
                    lbl_aviso.configure(text=str(exc))
                libres = [h["id_horario"] for h in estado_ui["horarios"] if not h["ocupado"] and not h["pasado"]]
                if self.form["id_horario"] not in libres:
                    self.form["id_horario"] = libres[0] if libres else None

            for hijo in marco_horarios.winfo_children():
                hijo.destroy()
            if not estado_ui["horarios"]:
                self._etiqueta(marco_horarios, "Esta cancha no tiene horarios para esa fecha.", suave=True,
                               fuente=self.f_pequena).grid(row=0, column=0, columnspan=3, sticky="w")
                return
            for i, h in enumerate(estado_ui["horarios"]):
                activo = h["id_horario"] == self.form["id_horario"]
                boton = ctk.CTkButton(
                    marco_horarios, text=h["texto"], height=48, corner_radius=10, font=self.f_negrita, border_width=2,
                    fg_color=PRIMARIO_CLARO if activo else TARJETA, border_color=PRIMARIO if activo else BORDE,
                    text_color=PRIMARIO_HOVER if activo else TEXTO, hover_color=PRIMARIO_CLARO,
                    command=lambda v=h["id_horario"]: (self.form.update(id_horario=v), actualizar()),
                )
                if h["ocupado"] or h["pasado"]:
                    motivo = "ocupado" if h["ocupado"] else "ya pasó"
                    boton.configure(state="disabled", text=f"{h['texto']}\n{motivo}", fg_color=FONDO,
                                    text_color_disabled=TEXTO_SUAVE)
                boton.grid(row=i // 3, column=i % 3, sticky="ew", padx=4, pady=4)

        def actualizar(*_args) -> None:
            self.form["fecha"] = entrada_fecha.get().strip()
            pintar_seleccion()
            sesion = self.app.sesion
            codigo = self.form["escenario"]
            filas_resumen["cancha"].configure(text=nombres.get(codigo, "—"))
            filas_resumen["fecha"].configure(text=self.form["fecha"] or "—")
            filas_resumen["usuario"].configure(text=sesion.tipo_usuario.value.title() if sesion else "—")
            lbl_aviso.configure(text="")

            if modo_bd:
                pintar_horarios()
                horario = next((h for h in estado_ui["horarios"] if h["id_horario"] == self.form["id_horario"]), None)
                filas_resumen["horario"].configure(text=horario["texto"] if horario else "—")
                filas_resumen["horas"].configure(text=f"{horario['horas']:g} h" if horario else "—")
                if horario is None:
                    for clave in ("tarifa", "descuento"):
                        filas_resumen[clave].configure(text="—")
                    lbl_total.configure(text="—")
                    return
                try:
                    cot = self.app.cotizar_horario(codigo or "", horario["id_horario"])
                except (ValueError, KeyError, RuntimeError) as exc:
                    lbl_total.configure(text="—")
                    lbl_aviso.configure(text=str(exc.args[0] if exc.args else exc))
                    return
                filas_resumen["tarifa"].configure(text=formato_cop(cot.tarifa_base))
                filas_resumen["descuento"].configure(
                    text=f"− {formato_cop(cot.valor_descuento)}" if cot.valor_descuento else "Sin descuento")
                lbl_total.configure(text="Gratis" if cot.monto_final == 0 else formato_cop(cot.monto_final))
                return

            franja = FranjaHoraria(self.form["franja"])
            horas = self.form["horas"]
            lbl_horas.configure(text=f"{horas:g} hora" + ("" if horas == 1 else "s"))
            filas_resumen["franja"].configure(text=franja.value.title())
            filas_resumen["horas"].configure(text=f"{horas:g} h")
            try:
                total = self.app.cotizar(codigo or "", horas, franja)
                por_hora = round(total / horas) if horas else 0
                filas_resumen["tarifa"].configure(text="Gratis" if por_hora == 0 else formato_cop(por_hora))
                lbl_total.configure(text="Gratis" if total == 0 else formato_cop(total))
            except (ValueError, KeyError) as exc:
                lbl_total.configure(text="—")
                lbl_aviso.configure(text=str(exc.args[0] if exc.args else exc))

        def seleccionar_cancha(codigo: str) -> None:
            self.form["escenario"] = codigo
            actualizar()

        def poner_fecha(valor: str) -> None:
            entrada_fecha.delete(0, "end")
            entrada_fecha.insert(0, valor)
            actualizar()

        def cambiar_horas(delta: float) -> None:
            self.form["horas"] = min(8.0, max(0.5, self.form["horas"] + delta))
            actualizar()

        def confirmar() -> None:
            actualizar()
            try:
                if modo_bd:
                    reserva = self.app.crear_reserva_bd(self.form["escenario"] or "", self.form["id_horario"],
                                                        self.form["fecha"])
                else:
                    reserva = self.app.crear_reserva(self.form["escenario"] or "", self.form["horas"],
                                                     FranjaHoraria(self.form["franja"]), self.form["fecha"])
            except (ValueError, KeyError, RuntimeError, PermissionError) as exc:
                lbl_aviso.configure(text=str(exc.args[0] if exc.args else exc))
                estado_ui["clave_horarios"] = None  # fuerza releer horarios ocupados
                return
            self._mostrar_comprobante(reserva, nombres.get(reserva.escenario, reserva.escenario))

        entrada_fecha.bind("<KeyRelease>", actualizar)
        actualizar()

    def _mostrar_comprobante(self, reserva, nombre_cancha: str) -> None:
        ventana = self._dialogo("Reserva confirmada", 420, 470)
        cuerpo = ctk.CTkFrame(ventana, fg_color="transparent")
        cuerpo.pack(fill="both", expand=True, padx=30, pady=26)
        ctk.CTkLabel(cuerpo, text="✓", width=64, height=64, corner_radius=32, fg_color=PRIMARIO_CLARO,
                     text_color=EXITO_TEXTO, font=ctk.CTkFont("Segoe UI", 30, "bold")).pack()
        pendiente = reserva.estado == "PENDIENTE"
        self._etiqueta(cuerpo, "¡Reserva registrada!" if pendiente else "¡Reserva confirmada!",
                       fuente=self.f_subtitulo).pack(pady=(12, 2))
        self._etiqueta(cuerpo, "Pendiente de pago: págala en la app web o en caja" if pendiente
                       else "Presenta este código al llegar a la cancha", suave=True).pack()
        ctk.CTkLabel(cuerpo, text=reserva.codigo_reserva, font=ctk.CTkFont("Consolas", 24, "bold"),
                     text_color=PRIMARIO_HOVER, fg_color=PRIMARIO_CLARO, corner_radius=10, height=48,
                     padx=20).pack(pady=16)
        detalle = ctk.CTkFrame(cuerpo, fg_color=FONDO, corner_radius=12)
        detalle.pack(fill="x")
        cuando = f"{reserva.fecha} · {reserva.horario}" if reserva.horario else f"{reserva.fecha} · {reserva.franja.title()}"
        for titulo, valor in (("Cancha", nombre_cancha), ("Fecha", cuando),
                              ("Duración", f"{reserva.horas_reservadas:g} h"),
                              ("Valor", "Gratis" if reserva.valor_cop == 0 else f"{formato_cop(reserva.valor_cop)} COP")):
            fila = ctk.CTkFrame(detalle, fg_color="transparent")
            fila.pack(fill="x", padx=16, pady=5)
            self._etiqueta(fila, titulo, suave=True).pack(side="left")
            self._etiqueta(fila, valor, fuente=self.f_negrita).pack(side="right")

        def ver_reservas() -> None:
            ventana.destroy()
            self.mostrar_pagina("reservas")

        botones = ctk.CTkFrame(cuerpo, fg_color="transparent")
        botones.pack(side="bottom", fill="x")
        self._boton(botones, "Ver mis reservas", ver_reservas).pack(side="right", expand=True, fill="x", padx=(6, 0))
        self._boton(botones, "Cerrar", ventana.destroy, "secundario").pack(side="right", expand=True, fill="x",
                                                                           padx=(0, 6))

    # ============================================================== reservas
    def _pagina_reservas(self) -> None:
        es_admin = bool(self.app.sesion and self.app.sesion.es_admin)
        self._encabezar("Reservas" if es_admin else "Mis reservas",
                        "Gestiona el ingreso y cierre de uso de las canchas" if es_admin
                        else "Consulta y cancela tus reservas")
        todas = list(reversed(self.app.listar_reservas_visibles()))
        filtros = {
            "Todas": lambda r: True,
            "Activas": lambda r: r.estado in ("PENDIENTE", "RESERVADA", "EN_USO"),
            "Finalizadas": lambda r: r.estado == "FINALIZADA",
            "Canceladas": lambda r: r.estado == "CANCELADA",
        }

        barra = ctk.CTkFrame(self.area, fg_color="transparent")
        barra.pack(fill="x", padx=20, pady=(4, 10))
        valores = [f"{n} ({sum(1 for r in todas if f(r))})" for n, f in filtros.items()]
        seleccionado = next(v for v in valores if v.startswith(self.filtro_reservas))
        self._segmentos(
            barra, valores, seleccionado,
            lambda v: (setattr(self, "filtro_reservas", v.split(" (")[0]), self.mostrar_pagina("reservas")),
            fondo=TARJETA, altura=42,
        ).pack(side="left")
        self._boton(barra, "＋  Nueva reserva", lambda: self.mostrar_pagina("reservar"), width=160).pack(side="right")

        visibles = [r for r in todas if filtros[self.filtro_reservas](r)]
        if not visibles:
            vacio = self._tarjeta(self.area)
            vacio.pack(fill="x", padx=20, pady=6)
            ctk.CTkLabel(vacio, text="🗓", font=ctk.CTkFont("Segoe UI Emoji", 40)).pack(pady=(34, 6))
            self._etiqueta(vacio, "No hay reservas aquí todavía", fuente=self.f_subtitulo).pack()
            self._etiqueta(vacio, "Cuando agendes una cancha aparecerá en esta lista.", suave=True).pack(pady=(2, 16))
            self._boton(vacio, "Reservar una cancha", lambda: self.mostrar_pagina("reservar"),
                        width=200).pack(pady=(0, 34))
            return

        for r in visibles:
            esc = self._escenario(r.escenario)
            tarjeta = self._tarjeta(self.area)
            tarjeta.pack(fill="x", padx=20, pady=5)
            fila = ctk.CTkFrame(tarjeta, fg_color="transparent")
            fila.pack(fill="x", padx=18, pady=14)

            self._icono_disciplina(fila, esc.disciplina if esc else "", 50).pack(side="left")
            info = ctk.CTkFrame(fila, fg_color="transparent")
            info.pack(side="left", padx=14)
            titulo = ctk.CTkFrame(info, fg_color="transparent")
            titulo.pack(anchor="w")
            self._etiqueta(titulo, esc.nombre if esc else r.escenario, fuente=self.f_negrita).pack(side="left")
            ctk.CTkLabel(titulo, text=r.codigo_reserva, font=ctk.CTkFont("Consolas", 11, "bold"),
                         text_color=TEXTO_SUAVE, fg_color=FONDO, corner_radius=6, padx=6).pack(side="left", padx=8)
            franja = "☀ Diurna" if r.franja == "DIURNA" else "🌙 Nocturna"
            cuando = f"🕒 {r.horario}" if r.horario else franja
            detalle = f"📅 {r.fecha}   ·   {cuando}   ·   ⏱ {r.horas_reservadas:g} h"
            if r.estado == "FINALIZADA":
                detalle += f" (usó {r.horas_consumidas:g} h)"
            self._etiqueta(info, detalle, suave=True, fuente=self.f_pequena).pack(anchor="w", pady=(2, 0))
            if es_admin:
                self._etiqueta(info, f"👤 {r.usuario} · {r.tipo_usuario.title()}", suave=True,
                               fuente=self.f_pequena).pack(anchor="w")

            acciones = ctk.CTkFrame(fila, fg_color="transparent")
            acciones.pack(side="right")
            if es_admin and r.estado == "EN_USO":
                self._boton(acciones, "Check-out", lambda c=r.codigo_reserva: self._checkout(c),
                            width=110, height=34).pack(side="right", padx=(8, 0))
            if es_admin and r.estado == "RESERVADA":
                self._boton(acciones, "Check-in", lambda c=r.codigo_reserva: self._checkin(c),
                            width=100, height=34).pack(side="right", padx=(8, 0))
            if es_admin and r.estado == "PENDIENTE":
                self._boton(acciones, "Registrar pago", lambda c=r.codigo_reserva: self._registrar_pago(c),
                            width=130, height=34).pack(side="right", padx=(8, 0))
            if r.estado in ("PENDIENTE", "RESERVADA"):
                self._boton(acciones, "Cancelar", lambda c=r.codigo_reserva: self._cancelar(c), "secundario",
                            width=100, height=34).pack(side="right", padx=(8, 0))

            derecha = ctk.CTkFrame(fila, fg_color="transparent")
            derecha.pack(side="right", padx=16)
            self._etiqueta(derecha, "Gratis" if r.valor_cop == 0 else formato_cop(r.valor_cop),
                           fuente=self.f_subtitulo).pack(anchor="e")
            self._insignia(derecha, r.estado).pack(anchor="e", pady=(4, 0))

    def _cancelar(self, codigo: str) -> None:
        self.confirmar("Cancelar reserva", f"¿Seguro que quieres cancelar la reserva {codigo}? "
                                           "La cancha quedará libre para otras personas.",
                       "Sí, cancelar", lambda: self._accion(lambda: self.app.cancelar_reserva(codigo),
                                                            f"Reserva {codigo} cancelada."), peligro=True)

    def _registrar_pago(self, codigo: str) -> None:
        def guardar(valores: dict[str, str]) -> bool:
            comprobante = self.app.confirmar_pago(codigo, valores["metodo"])
            self.mostrar_pagina(self.pagina_actual)
            self.notificar(f"Pago registrado. Comprobante {comprobante}.")
            return True

        self.pedir_datos("Registrar pago", f"Pago presencial en caja de la reserva {codigo}. "
                                           "Queda guardado en pagos y comprobantes.",
                         [("metodo", "Método de pago", "Efectivo")], "Registrar", guardar)

    def _checkin(self, codigo: str) -> None:
        self._accion(lambda: self.app.registrar_checkin(codigo),
                     lambda r: f"Ingreso registrado. {r.escenario} está en uso.")

    def _checkout(self, codigo: str) -> None:
        reserva = next((r for r in self.app.reservas if r.codigo_reserva == codigo), None)
        sugerido = f"{reserva.horas_reservadas:g}" if reserva else "1"

        def guardar(valores: dict[str, str]) -> bool:
            try:
                horas = float(valores["horas"].replace(",", "."))
            except ValueError as exc:
                raise ValueError("Las horas deben ser un número (ej. 1.5).") from exc
            r = self.app.registrar_checkout(codigo, horas, valores["novedades"])
            self.mostrar_pagina(self.pagina_actual)
            self.notificar(f"Uso finalizado: {r.horas_consumidas:g} h consumidas.")
            return True

        self.pedir_datos("Cierre de uso", f"Registra cuánto tiempo se usó realmente la cancha ({codigo}).",
                         [("horas", "Horas consumidas", sugerido), ("novedades", "Novedades (opcional)", "")],
                         "Finalizar", guardar)

    # =============================================================== tarifas
    def _pagina_tarifas(self) -> None:
        if self.app.modo_bd:
            self._pagina_tarifas_bd()
            return
        self._encabezar("Tarifas", "Valor por hora según el tipo de usuario y la franja")
        tarjeta = self._tarjeta(self.area)
        tarjeta.pack(fill="x", padx=20, pady=4)
        tabla = ctk.CTkFrame(tarjeta, fg_color="transparent")
        tabla.pack(fill="x", padx=22, pady=18)
        pesos = (4, 3, 3, 2, 2)
        for i, peso in enumerate(pesos):
            tabla.grid_columnconfigure(i, weight=peso, uniform="t")

        for i, titulo in enumerate(("Escenario", "Institucional / h", "Externo / h", "Recargo noche", "")):
            self._etiqueta(tabla, titulo.upper(), suave=True, fuente=self.f_pequena_negrita).grid(
                row=0, column=i, sticky="w", padx=6, pady=(0, 8))

        for fila_i, (codigo, regla) in enumerate(self.app.tarifas.catalogo().items(), start=1):
            esc = self._escenario(codigo)
            ctk.CTkFrame(tabla, height=1, fg_color=BORDE).grid(row=fila_i * 2 - 1, column=0, columnspan=5,
                                                               sticky="ew")
            r = fila_i * 2
            celda = ctk.CTkFrame(tabla, fg_color="transparent")
            celda.grid(row=r, column=0, sticky="w", padx=6, pady=12)
            self._icono_disciplina(celda, esc.disciplina if esc else "", 40).pack(side="left")
            self._etiqueta(celda, regla.escenario, fuente=self.f_negrita).pack(side="left", padx=10)

            entradas = []
            for col, valor in ((1, str(regla.tarifa_institucional_hora)), (2, str(regla.tarifa_externo_hora)),
                               (3, f"{regla.recargo_nocturno_pct * 100:g}")):
                entrada = ctk.CTkEntry(tabla, height=36, corner_radius=8, border_color=BORDE, font=self.f_normal,
                                       width=110)
                entrada.insert(0, valor)
                entrada.grid(row=r, column=col, sticky="w", padx=6)
                entradas.append(entrada)

            def guardar(c=codigo, e=entradas) -> None:
                def accion():
                    try:
                        inst, ext, rec = int(e[0].get()), int(e[1].get()), float(e[2].get().replace(",", "."))
                    except ValueError as exc:
                        raise ValueError("Escribe valores numéricos (sin puntos ni $).") from exc
                    self.app.actualizar_tarifa(c, inst, ext, rec / 100)

                self._accion(accion, f"Tarifa de {c} actualizada.")

            self._boton(tabla, "Guardar", guardar, "suave", width=90, height=34).grid(row=r, column=4, sticky="e",
                                                                                      padx=6)

        self._etiqueta(self.area, "Valores en pesos colombianos (COP). Una tarifa de 0 significa uso gratuito. "
                                  "El recargo nocturno se expresa en porcentaje.",
                       suave=True, fuente=self.f_pequena).pack(anchor="w", padx=24, pady=8)

    def _pagina_tarifas_bd(self) -> None:
        """Tarifas leídas de `canchas.tarifa`; lo institucional aplica `descuentos_usuarios` vigentes."""
        self._encabezar("Tarifas", "Valor por hora de cada cancha en la base de datos compartida")
        tarjeta = self._tarjeta(self.area)
        tarjeta.pack(fill="x", padx=20, pady=4)
        tabla = ctk.CTkFrame(tarjeta, fg_color="transparent")
        tabla.pack(fill="x", padx=22, pady=18)
        for i, peso in enumerate((4, 3, 3, 2)):
            tabla.grid_columnconfigure(i, weight=peso, uniform="t")

        for i, titulo in enumerate(("Escenario", "Tarifa / h", "Con descuento usuario", "")):
            self._etiqueta(tabla, titulo.upper(), suave=True, fuente=self.f_pequena_negrita).grid(
                row=0, column=i, sticky="w", padx=6, pady=(0, 8))

        for fila_i, (codigo, regla) in enumerate(self.app.tarifas.catalogo().items(), start=1):
            esc = self._escenario(codigo)
            ctk.CTkFrame(tabla, height=1, fg_color=BORDE).grid(row=fila_i * 2 - 1, column=0, columnspan=4,
                                                               sticky="ew")
            r = fila_i * 2
            celda = ctk.CTkFrame(tabla, fg_color="transparent")
            celda.grid(row=r, column=0, sticky="w", padx=6, pady=12)
            self._icono_disciplina(celda, esc.disciplina if esc else "", 40).pack(side="left")
            self._etiqueta(celda, regla.escenario, fuente=self.f_negrita).pack(side="left", padx=10)

            entrada = ctk.CTkEntry(tabla, height=36, corner_radius=8, border_color=BORDE, font=self.f_normal,
                                   width=120)
            entrada.insert(0, str(regla.tarifa_externo_hora))
            entrada.grid(row=r, column=1, sticky="w", padx=6)
            institucional = regla.tarifa_institucional_hora
            self._etiqueta(tabla, "Gratis" if institucional == 0 else formato_cop(institucional),
                           fuente=self.f_negrita).grid(row=r, column=2, sticky="w", padx=6)

            def guardar(c=codigo, e=entrada) -> None:
                def accion():
                    try:
                        valor = int(e.get())
                    except ValueError as exc:
                        raise ValueError("Escribe un valor numérico (sin puntos ni $).") from exc
                    self.app.actualizar_tarifa(c, 0, valor, 0.0)

                self._accion(accion, "Tarifa actualizada en la base de datos.")

            self._boton(tabla, "Guardar", guardar, "suave", width=90, height=34).grid(row=r, column=3, sticky="e",
                                                                                      padx=6)

        self._etiqueta(self.area, "Valores en pesos colombianos (COP). El valor con descuento sale de los "
                                  "descuentos vigentes registrados en la base de datos.",
                       suave=True, fuente=self.f_pequena).pack(anchor="w", padx=24, pady=8)

    # ============================================================== reportes
    def _pagina_reportes(self) -> None:
        self._encabezar("Reportes", "Ocupación, consumo y recaudo (sin reservas canceladas)")
        reservas = [r for r in self.app.listar_reservas_visibles() if r.estado != "CANCELADA"]
        resumen = self.app.reportes.generar_resumen(asdict(r) for r in reservas)

        datos = self._cuadricula(self.area, 4)
        datos.pack(fill="x", padx=14, pady=(4, 6))
        for i, (titulo, valor, color, fondo) in enumerate((
            ("Reservas", str(resumen.total_reservas), PRIMARIO, PRIMARIO_CLARO),
            ("Horas reservadas", f"{resumen.horas_reservadas:g} h", "#2563EB", "#DBEAFE"),
            ("Horas consumidas", f"{resumen.horas_consumidas:g} h", "#7C3AED", "#EDE9FE"),
            ("Recaudo estimado", formato_cop(resumen.recaudo_estimado_cop), "#D97706", "#FEF3C7"),
        )):
            self._tarjeta_dato(datos, titulo, valor, color, fondo).grid(row=0, column=i, sticky="nsew",
                                                                        padx=6, pady=6)

        cuadricula = self._cuadricula(self.area, 2)
        cuadricula.pack(fill="x", padx=14)

        def barras(columna: int, titulo: str, items: list[tuple[str, float, str]], sufijo: str) -> None:
            tarjeta = self._tarjeta(cuadricula)
            tarjeta.grid(row=0, column=columna, sticky="nsew", padx=6, pady=6)
            cuerpo = ctk.CTkFrame(tarjeta, fg_color="transparent")
            cuerpo.pack(fill="both", expand=True, padx=22, pady=20)
            self._etiqueta(cuerpo, titulo, fuente=self.f_subtitulo).pack(anchor="w", pady=(0, 10))
            maximo = max((v for _, v, _ in items), default=0) or 1
            for nombre, valor, color in items:
                fila = ctk.CTkFrame(cuerpo, fg_color="transparent")
                fila.pack(fill="x", pady=(8, 2))
                self._etiqueta(fila, nombre).pack(side="left")
                self._etiqueta(fila, f"{valor:g}{sufijo}", fuente=self.f_negrita).pack(side="right")
                barra = ctk.CTkProgressBar(cuerpo, height=10, corner_radius=5, progress_color=color,
                                           fg_color=FONDO)
                barra.pack(fill="x")
                barra.set(valor / maximo)
                if valor == 0:
                    barra.configure(progress_color=FONDO)

        barras(0, "Reservas por tipo de usuario", [
            ("Institucional", resumen.reservas_institucionales, PRIMARIO),
            ("Externo", resumen.reservas_externas, "#F59E0B"),
        ], "")
        colores = [PRIMARIO, ACENTO, "#F59E0B", "#3B82F6", "#8B5CF6"]
        barras(1, "Horas reservadas por cancha", [
            (e.nombre, sum(r.horas_reservadas for r in reservas if r.escenario == e.codigo), colores[i % len(colores)])
            for i, e in enumerate(self.app.supervisor.listar_escenarios())
        ], " h")

        acciones = ctk.CTkFrame(self.area, fg_color="transparent")
        acciones.pack(fill="x", padx=20, pady=10)
        self._boton(acciones, "⬇  Exportar CSV", self._exportar_csv, width=170).pack(side="right")

    def _exportar_csv(self) -> None:
        reservas = self.app.listar_reservas_visibles()
        if not reservas:
            self.notificar("No hay reservas para exportar.", error=True)
            return
        ruta = filedialog.asksaveasfilename(parent=self.root, defaultextension=".csv",
                                            initialfile=f"reporte_reservas_{datetime.now():%Y%m%d_%H%M}.csv",
                                            filetypes=[("CSV", "*.csv")])
        if not ruta:
            return
        destino = self.app.reportes.exportar_csv([asdict(r) for r in reservas], Path(ruta))
        self.notificar(f"Reporte guardado: {destino.name}")
