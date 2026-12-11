# App Escritorio_Robinson — Sistema de Reserva de Canchas Deportivas

Módulo de **aplicación de escritorio** para el proyecto **Sistema de Reserva de Canchas Deportivas** (Arquitectura de Software — CUN).

## Alcance del módulo

Esta carpeta contiene exclusivamente la capa cliente de escritorio y su lógica de consumo/gestión local en **Python** (compatible con arquitectura dual hacia **Java/JavaFX** según el documento de arquitectura):

- `escritorio/main_app.py`: Punto de entrada de la aplicación de escritorio, autenticación institucional/externa, consulta de disponibilidad y agendamiento.
- `admin/supervision_admin.py`: Panel de supervisión administrativa, auditoría de reservas y control de consumo/uso de escenarios deportivos.
- `reportes/generador_reportes.py`: Generación de reportes operativos y consolidados (CSV / resumen tabular).
- `tarifas/gestion_tarifas.py`: Gestión de tarifas por tipo de usuario (institucional vs. externo), franja horaria y tipo de cancha.
- `apis/conexion_bd.py`: Adaptador de conexión a la base de datos compartida (módulo `DB_Yeison`) configurado exclusivamente mediante variables de entorno (`.env`).
- `docs/arquitectura-escritorio.md`: Resumen arquitectónico del módulo de escritorio.
- `ejecucion/run_app.ps1`: Script de ejecución para Windows PowerShell.

## Configuración rápida

1. Copiar `.env.example` a `.env` dentro de `App Escritorio_Robinson/` y completar las credenciales entregadas por el equipo de base de datos.
2. Ejecutar desde PowerShell:

```powershell
.\ejecucion\run_app.ps1
```

> **Nota de seguridad:** No se incluyen credenciales quemadas en el código fuente. Toda conexión a base de datos lee variables de entorno en tiempo de ejecución.
