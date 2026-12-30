"""
Módulo de conexión e integración con la base de datos compartida (DB_Yeison).

Lee exclusivamente variables de entorno (y opcionalmente un archivo `.env` local
dentro de `App Escritorio_Robinson`) sin almacenar credenciales en el código fuente.
"""

from __future__ import annotations

import os
import sys
import time
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Iterable, Optional, Sequence


# En el .exe, el código se extrae en una carpeta temporal: el .env se busca junto al ejecutable.
BASE_DIR = (
    Path(sys.executable).resolve().parent
    if getattr(sys, "frozen", False)
    else Path(__file__).resolve().parent.parent
)

# Marcador para reutilizar el id generado por la sentencia anterior en una transacción.
ID_ANTERIOR = "{id_anterior}"

# Motores aceptados en DB_ENGINE. Supabase es PostgreSQL.
MOTORES_POSTGRES = ("postgresql", "postgres", "supabase")


def cargar_entorno_local(ruta_env: Optional[Path] = None) -> None:
    """Carga variables desde `.env` local si existe, sin sobrescribir variables activas."""
    archivo = ruta_env or (BASE_DIR / ".env")
    if not archivo.is_file():
        return

    for linea in archivo.read_text(encoding="utf-8").splitlines():
        limpia = linea.strip()
        if not limpia or limpia.startswith("#") or "=" not in limpia:
            continue
        clave, valor = limpia.split("=", 1)
        clave = clave.strip()
        valor = valor.strip().strip('"').strip("'")
        if clave and clave not in os.environ:
            os.environ[clave] = valor


@dataclass(frozen=True)
class ConfiguracionBD:
    """Parámetros de conexión obtenidos desde variables de entorno."""

    engine: str
    host: str
    port: int
    name: str
    user: str
    password: str
    ssl_mode: str = "prefer"
    connect_timeout: int = 8

    @classmethod
    def desde_entorno(cls) -> "ConfiguracionBD":
        cargar_entorno_local()
        engine = os.getenv("DB_ENGINE", "mysql").strip().lower()
        puerto = os.getenv("DB_PORT", "").strip() or ("5432" if engine in MOTORES_POSTGRES else "3306")
        return cls(
            engine=engine,
            host=os.getenv("DB_HOST", "").strip(),
            port=int(puerto),
            name=os.getenv("DB_NAME", "").strip(),
            user=os.getenv("DB_USER", "").strip(),
            password=os.getenv("DB_PASSWORD", ""),
            ssl_mode=os.getenv("DB_SSL_MODE", "prefer").strip(),
            connect_timeout=int(os.getenv("DB_CONNECT_TIMEOUT", "8")),
        )

    @property
    def es_postgres(self) -> bool:
        return self.engine in MOTORES_POSTGRES

    def esta_completa(self) -> bool:
        return all([self.engine, self.host, self.name, self.user])

    def resumen_seguro(self) -> dict[str, Any]:
        """Devuelve metadatos de conexión sin exponer la contraseña."""
        return {
            "engine": self.engine,
            "host": self.host or "(no configurado)",
            "port": self.port,
            "name": self.name or "(no configurado)",
            "user": self.user or "(no configurado)",
            "ssl_mode": self.ssl_mode,
            "connect_timeout": self.connect_timeout,
            "credenciales_configuradas": bool(self.password),
        }


class ConexionBD:
    """Adaptador de solo consumo/integración para la base de datos compartida."""

    def __init__(self, config: Optional[ConfiguracionBD] = None) -> None:
        self.config = config or ConfiguracionBD.desde_entorno()
        self._conexion: Any = None

    def conectar(self) -> Any:
        """
        Devuelve una conexión según el motor configurado en variables de entorno.

        En PostgreSQL se reutiliza la que ya está abierta: Supabase está en internet y
        abrir una por consulta tarda cerca de un segundo cada vez.
        """
        if self._conexion is not None and not self._conexion.closed:
            return self._conexion
        self._conexion = None
        if not self.config.esta_completa():
            raise RuntimeError(
                "Configuración de BD incompleta. Define DB_ENGINE, DB_HOST, DB_NAME y DB_USER en .env."
            )

        if self.config.es_postgres:
            conexion = self._conectar_postgres()
            # Cada lectura se confirma sola; las escrituras abren su propia transacción.
            conexion.autocommit = True
            return conexion
        if self.config.engine == "mysql":
            return self._conectar_mysql()

        raise ValueError(f"Motor de base de datos no soportado: {self.config.engine}")

    def _conectar_postgres(self) -> Any:
        try:
            import psycopg  # type: ignore

            # Un corte breve de internet o de DNS no debe dejar la app sin base de datos.
            for intento in (1, 2, 3):
                try:
                    self._conexion = psycopg.connect(
                        host=self.config.host,
                        port=self.config.port,
                        dbname=self.config.name,
                        user=self.config.user,
                        password=self.config.password,
                        sslmode=self.config.ssl_mode,
                        connect_timeout=self.config.connect_timeout,
                        # El pooler de Supabase en modo transacción no admite sentencias preparadas.
                        prepare_threshold=None,
                    )
                    return self._conexion
                except psycopg.OperationalError as exc:
                    if "resolve host" not in str(exc) or intento == 3:
                        raise
                    time.sleep(intento)
        except ImportError:
            pass

        try:
            import psycopg2  # type: ignore

            self._conexion = psycopg2.connect(
                host=self.config.host,
                port=self.config.port,
                dbname=self.config.name,
                user=self.config.user,
                password=self.config.password,
                sslmode=self.config.ssl_mode,
                connect_timeout=self.config.connect_timeout,
            )
            return self._conexion
        except ImportError as exc:
            raise RuntimeError(
                "Driver PostgreSQL no instalado (instala 'psycopg' o 'psycopg2-binary')."
            ) from exc

    def _conectar_mysql(self) -> Any:
        try:
            import mysql.connector  # type: ignore

            self._conexion = mysql.connector.connect(
                host=self.config.host,
                port=self.config.port,
                database=self.config.name,
                user=self.config.user,
                password=self.config.password,
                connection_timeout=self.config.connect_timeout,
            )
            return self._conexion
        except ImportError as exc:
            raise RuntimeError(
                "Driver MySQL no instalado (instala 'mysql-connector-python')."
            ) from exc

    def probar_conexion(self) -> tuple[bool, str]:
        """Verifica conectividad con la base de datos compartida y cierra de inmediato."""
        if not self.config.esta_completa():
            return False, "Variables de entorno de BD incompletas (revisa .env)."

        try:
            conn = self.conectar()
            cursor = conn.cursor()
            try:
                cursor.execute("SELECT 1")
                cursor.fetchone()
            finally:
                cursor.close()
            return True, f"Conexión exitosa a {self.config.engine} ({self.config.host}:{self.config.port})."
        except Exception as exc:  # noqa: BLE001 - diagnóstico seguro hacia UI
            return False, f"Sin conexión a BD compartida: {exc}"
        finally:
            self._liberar()

    def consultar(self, sql: str, params: Optional[Iterable[Any]] = None) -> list[dict[str, Any]]:
        """Ejecuta una consulta de lectura parametrizada y devuelve filas como diccionarios."""
        valores = tuple(params or ())
        reutilizada = self._conexion is not None
        try:
            return self._leer(sql, valores)
        except Exception:
            # Si la conexión reutilizada se había caído, se abre otra y se repite una vez.
            if not reutilizada or (self._conexion is not None and not self._conexion.closed):
                raise
            return self._leer(sql, valores)

    def _leer(self, sql: str, valores: tuple) -> list[dict[str, Any]]:
        conn = self.conectar()
        try:
            cursor = conn.cursor()
            try:
                cursor.execute(sql, valores)
                columnas = [col[0] for col in (cursor.description or ())]
                filas = cursor.fetchall()
                return [dict(zip(columnas, fila)) for fila in filas]
            finally:
                cursor.close()
        finally:
            self._liberar()

    def ejecutar_transaccion(self, sentencias: Sequence[tuple[str, Iterable[Any]]]) -> list[int]:
        """
        Ejecuta varias sentencias de escritura parametrizadas en una sola transacción.

        Cada sentencia puede usar el marcador `{id_anterior}` dentro de sus parámetros
        (como valor literal) para recibir el id generado por la sentencia previa.
        Devuelve la lista de ids autogenerados de cada sentencia (0 si no es un INSERT).
        Si alguna falla, se revierte todo (rollback).
        """
        if self.config.es_postgres:
            self.consultar("SELECT 1")  # reconecta aquí si hace falta: una escritura no se repite
        conn = self.conectar()
        ids: list[int] = []
        try:
            if self.config.es_postgres:
                conn.autocommit = False
            cursor = conn.cursor()
            try:
                for sql, params in sentencias:
                    valores = tuple(
                        (ids[-1] if ids else None) if p == ID_ANTERIOR else p for p in (params or ())
                    )
                    ids.append(self._ejecutar_y_obtener_id(cursor, sql, valores))
                conn.commit()
            except Exception:
                conn.rollback()
                raise
            finally:
                cursor.close()
            return ids
        finally:
            if self.config.es_postgres and not conn.closed:
                conn.autocommit = True
            self._liberar()

    def _ejecutar_y_obtener_id(self, cursor: Any, sql: str, valores: tuple) -> int:
        """
        Ejecuta una sentencia y devuelve el id generado, según el motor.

        MySQL lo entrega en `lastrowid`. PostgreSQL no tiene ese dato, así que en los
        INSERT se pide con `RETURNING *`: la primera columna de cada tabla es su id.
        """
        if not self.config.es_postgres:
            cursor.execute(sql, valores)
            return int(getattr(cursor, "lastrowid", 0) or 0)

        if not sql.lstrip().upper().startswith("INSERT"):
            cursor.execute(sql, valores)
            return 0
        cursor.execute(f"{sql} RETURNING *", valores)
        return int(cursor.fetchone()[0])

    def _liberar(self) -> None:
        """Cierra la conexión tras usarla, salvo en PostgreSQL, donde se reutiliza."""
        if not self.config.es_postgres:
            self.cerrar()

    def cerrar(self) -> None:
        if self._conexion is not None:
            try:
                self._conexion.close()
            finally:
                self._conexion = None
