# SIRCD: Sistema Integrado de Reserva de Canchas Deportivas

**Sitio web:** https://sircd-canchas.vercel.app

Proyecto de Arquitectura de Software (CUN). Tres aplicaciones que comparten una sola base de datos PostgreSQL en Supabase.

| Carpeta | Contenido | Responsable |
|---|---|---|
| `App Escritorio_Robinson` | Aplicación de escritorio (Python) y scripts SQL para Supabase | Robinson Rodríguez |
| `App_web` | Sitio web y API (PHP) | Diosenel Chinchilla |
| `App celular_Oscar` | Aplicación Android (Kotlin) | Oscar Guatama |
| `DB_Yeison` | Modelo original de la base de datos (MySQL/MariaDB) y su documentación | Yeison Matiz |
| `Ejecutables` | Programas listos para usar | Equipo |
| `Diagramas` | Diagramas de arquitectura (PNG y SVG) | Equipo |
| `Documento` | Documento del proyecto | Equipo |

## Base de datos

En el **SQL Editor** de un proyecto de Supabase, ejecuta en orden los archivos de `App Escritorio_Robinson/supabase`: `01_esquema.sql`, `02_datos_ejemplo.sql`, `03_cuentas_prueba.sql` y `04_web_y_movil.sql`.

Los datos de conexión van en un archivo `.env` que **nunca se sube al repositorio**. Se obtienen en Supabase, en **Connect > Session pooler**.

## Escritorio (Windows)

1. Descarga `Ejecutables/SIRCD-Escritorio.exe`.
2. Pon a su lado un archivo `.env` con los datos de conexión, a partir de `App Escritorio_Robinson/.env.example`. Sin ese archivo, la aplicación abre en modo local, con datos de demostración.
3. Ábrelo. Windows puede advertir que el editor es desconocido porque el programa no está firmado.

Desde el código, con Python 3.13: `.\ejecucion\run_app.ps1`. Para volver a crear el ejecutable: `.\ejecucion\crear_exe.ps1`.

## Web y API

Requiere PHP 8.1 o superior con `pdo_pgsql` activado.

1. Copia `App_web/.env.example` como `App_web/.env` y complétalo.
2. Desde la raíz del repositorio:

```powershell
php -S 0.0.0.0:8080 -t App_web
```

3. Abre `http://localhost:8080`.

El sitio está publicado en Vercel, que construye la imagen de `App_web/Dockerfile`. Los datos del `.env` se escriben allá como variables de entorno.

## Móvil (Android 7.0 o superior)

Instala `Ejecutables/SIRCD-Movil.apk` en el teléfono y acepta la instalación de aplicaciones de origen desconocido. Usa la API publicada en internet, así que no necesita configuración.

La dirección de la API está en `App celular_Oscar/Android/gradle.properties`, en `sircd.apiUrl`, y debe terminar en `/api/`. Al cambiarla hay que volver a crear el APK, con Android Studio o desde `App celular_Oscar/Android`:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK queda en `app/build/outputs/apk/debug`.

## Cuentas de prueba

`admin / admin` (administrador) y `user / user` (usuario). Son solo para la sustentación: hay que borrarlas antes de guardar datos reales.
