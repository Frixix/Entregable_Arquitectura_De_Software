"""
Módulo de conexión e integración con la base de datos compartida (DB_Yeison).

Lee exclusivamente variables de entorno (y opcionalmente un archivo `.env` local
dentro de `App Escritorio_Robinson`) sin almacenar credenciales en el código fuente.
"""

from __future__ import annotations

import os
from dataclasses import dataclass
from pathlib import Path
from typing import Any, Iterable, Optional, Sequence


BASE_DIR = Path(__file__).resolve().parent.parent

# Marcador para reutilizar el id generado por la sentencia anterior en una transacción.
ID_ANTERIOR = "{id_anterior}"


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
        return cls(
            engine=os.getenv("DB_ENGINE", "mysql").strip().lower(),
            host=os.getenv("DB_HOST", "").strip(),
            port=int(os.getenv("DB_PORT", "3306")),
            name=os.getenv("DB_NAME", "").strip(),
            user=os.getenv("DB_USER", "").strip(),
            password=os.getenv("DB_PASSWORD", ""),
            ssl_mode=os.getenv("DB_SSL_MODE", "prefer").strip(),
            connect_timeout=int(os.getenv("DB_CONNECT_TIMEOUT", "8")),
        )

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
        """Abre una conexión según el motor configurado en variables de entorno."""
        if not self.config.esta_completa():
            raise RuntimeError(
                "Configuración de BD incompleta. Define DB_ENGINE, DB_HOST, DB_NAME y DB_USER en .env."
            )

        if self.config.engine in {"postgresql", "postgres"}:
            return self._conectar_postgres()
        if self.config.engine == "mysql":
            return self._conectar_mysql()

        raise ValueError(f"Motor de base de datos no soportado: {self.config.engine}")

    def _conectar_postgres(self) -> Any:
        try:
            import psycopg  # type: ignore

            self._conexion = psycopg.connect(
                host=self.config.host,
                port=self.config.port,
                dbname=self.config.name,
                user=self.config.user,
                password=self.config.password,
                sslmode=self.config.ssl_mode,
                connect_timeout=self.config.connect_timeout,
            )
            return self._conexion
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
            self.cerrar()

    def consultar(self, sql: str, params: Optional[Iterable[Any]] = None) -> list[dict[str, Any]]:
        """Ejecuta una consulta de lectura parametrizada y devuelve filas como diccionarios."""
        conn = self.conectar()
        try:
            cursor = conn.cursor()
            try:
                cursor.execute(sql, tuple(params or ()))
                columnas = [col[0] for col in (cursor.description or ())]
                filas = cursor.fetchall()
                return [dict(zip(columnas, fila)) for fila in filas]
            finally:
                cursor.close()
        finally:
            self.cerrar()

    def ejecutar_transaccion(self, sentencias: Sequence[tuple[str, Iterable[Any]]]) -> list[int]:
        """
        Ejecuta varias sentencias de escritura parametrizadas en una sola transacción.

        Cada sentencia puede usar el marcador `{id_anterior}` dentro de sus parámetros
        (como valor literal) para recibir el id generado por la sentencia previa.
        Devuelve la lista de ids autogenerados (`lastrowid`) de cada sentencia.
        Si alguna falla, se revierte todo (rollback).
        """
        conn = self.conectar()
        ids: list[int] = []
        try:
            cursor = conn.cursor()
            try:
                for sql, params in sentencias:
                    valores = tuple(
                        (ids[-1] if ids else None) if p == ID_ANTERIOR else p for p in (params or ())
                    )
                    cursor.execute(sql, valores)
                    ids.append(int(getattr(cursor, "lastrowid", 0) or 0))
                conn.commit()
            except Exception:
                conn.rollback()
                raise
            finally:
                cursor.close()
            return ids
        finally:
            self.cerrar()

    def cerrar(self) -> None:
        if self._conexion is not None:
            try:
                self._conexion.close()
            finally:
                self._conexion = None
