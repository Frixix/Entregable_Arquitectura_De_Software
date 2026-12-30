# App Escritorio_Robinson — Sistema de Reserva de Canchas Deportivas

Módulo de **aplicación de escritorio** para el proyecto **Sistema de Reserva de Canchas Deportivas** (Arquitectura de Software — CUN).

## Alcance del módulo

Esta carpeta contiene exclusivamente la capa cliente de escritorio y su lógica de consumo/gestión local en **Python** (compatible con arquitectura dual hacia **Java/JavaFX** según el documento de arquitectura):

- `escritorio/main_app.py`: Punto de entrada y controlador: autenticación institucional/externa, agendamiento (con validación de solapamientos), cancelación, check-in/check-out y administración.
- `escritorio/interfaz.py`: Interfaz gráfica moderna (CustomTkinter) con menú lateral, tarjetas y notificaciones: inicio de sesión y pestañas de Escenarios, Nueva reserva (con cotización automática), Reservas, Tarifas (admin) y Reportes (con exportación CSV).
- `admin/supervision_admin.py`: Panel de supervisión administrativa, auditoría de reservas y control de consumo/uso de escenarios deportivos.
- `reportes/generador_reportes.py`: Generación de reportes operativos y consolidados (CSV / resumen tabular).
- `tarifas/gestion_tarifas.py`: Gestión de tarifas por tipo de usuario (institucional vs. externo), franja horaria y tipo de cancha.
- `apis/conexion_bd.py`: Adaptador de conexión a la base de datos compartida (módulo `DB_Yeison`) configurado exclusivamente mediante variables de entorno (`.env`).
- `apis/repositorio_sircd.py`: Consultas y escrituras sobre las tablas de la base `sircd` (usuarios, canchas, horarios, descuentos, reservas, historial, pagos y comprobantes), siguiendo la estructura definida por `DB_Yeison`.
- `docs/arquitectura-escritorio.md`: Resumen arquitectónico del módulo de escritorio.
- `ejecucion/run_app.ps1`: Script de ejecución para Windows PowerShell.

## Configuración rápida

1. Tener MySQL/MariaDB encendido (p. ej. XAMPP) con la base `sircd` importada desde `DB_Yeison/sircd.sql` (la misma que usa la app web).
   Copiar `.env.example` a `.env` dentro de `App Escritorio_Robinson/` y poner el usuario y la contraseña de MySQL.
2. Instalar dependencias (solo la primera vez; el script de ejecución lo hace automáticamente si faltan):

```powershell
python -m pip install -r requirements.txt
```

3. Ejecutar desde PowerShell:

```powershell
.\ejecucion\run_app.ps1
```

## Usar Supabase en lugar de MySQL

La app funciona con MySQL/MariaDB (por defecto) o con PostgreSQL en Supabase; se elige con `DB_ENGINE` en el `.env`. El esquema convertido y los pasos están en [`supabase/README.md`](supabase/README.md).

## Conexión con la base de datos `sircd`

Al abrir la app se prueba la conexión configurada en `.env`:

- **Conectada:** el inicio de sesión usa la misma cuenta de la app web (correo o código + contraseña, validada contra `usuarios.password_hash`). Canchas, horarios, tarifas, descuentos y reservas se leen de la base, y lo que se hace en el escritorio queda guardado allí:
  - **Nueva reserva:** se elige un horario de la tabla `horarios`; se guarda en `reservas` como `PENDIENTE` (igual que la web) con su tarifa y el mejor descuento vigente de `descuentos_usuarios`, más su registro en `historial_reservas`.
  - **Registrar pago (admin):** pasa la reserva a `CONFIRMADA` y crea el pago en `pagos` y el comprobante en `comprobantes`.
  - **Cancelar:** `CANCELADA` con motivo e historial.
  - **Check-in / Check-out (admin):** el ingreso se controla en la app (la BD no tiene estado "en uso"); el cierre pasa la reserva a `COMPLETADA` y guarda las horas consumidas en el historial.
  - **Bloquear / habilitar cancha y tarifas (admin):** actualizan `canchas.estado` y `canchas.tarifa`.
- **Sin conexión:** la app abre en **modo local** con canchas y tarifas de demostración en memoria (nada se guarda).

Para revisar la conexión sin abrir la ventana:

```powershell
.\ejecucion\run_app.ps1 --check
```

## Colores

La paleta sigue la de la app web del equipo (verde `#2c5f2d`, acento `#97bc62`, fondo `#f4f6f8`, error `#c53030`) y conserva la identidad del escritorio: menú lateral oscuro, tarjetas y las insignias de colores por estado.

> **Nota de seguridad:** No se incluyen credenciales quemadas en el código fuente. Toda conexión a base de datos lee variables de entorno en tiempo de ejecución.
