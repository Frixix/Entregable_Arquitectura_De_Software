# Arquitectura del Módulo de Escritorio — Sistema de Reserva de Canchas Deportivas

**Proyecto:** Sistema de Reserva de Canchas Deportivas  
**Materia:** Arquitectura de Software — CUN  
**Responsable del módulo:** App Escritorio_Robinson  
**Lenguajes permitidos en el módulo:** Python y Java  

---

## 1. Resumen del Sistema

El módulo de escritorio proporciona una estación de operación y administración presencial para la gestión integral de escenarios deportivos. Permite atender tanto a la **comunidad institucional** (estudiantes, docentes y personal administrativo) como a **usuarios externos** (visitantes y convenios), manteniendo sincronización con la base de datos central compartida.

---

## 2. Capacidades Funcionales Principales

### 2.1 Acceso Institucional y Externo
- **Perfil Institucional:** Autenticación con identificador institucional (código/correo institucional), acceso a tarifas preferenciales o exentas según política interna y validación de estado activo.
- **Perfil Externo:** Registro o validación por documento de identidad, aplicación automática de tarifa plena y trazabilidad de contacto.

### 2.2 Consulta en Tiempo Real
- Visualización por escenario deportivo (fútbol, baloncesto, voleibol, microfútbol, tenis), fecha y franja horaria.
- Estados normalizados de disponibilidad: `DISPONIBLE`, `RESERVADA`, `EN_USO`, `MANTENIMIENTO`.
- Actualización directa contra la base de datos compartida evitando solapamientos de horario.

### 2.3 Agendamiento y Gestión de Reservas
- Creación, consulta, reprogramación y cancelación de reservas por franjas horarias.
- Cálculo automático de tarifa aplicable según el tipo de usuario, duración y horario (diurno/nocturno).
- Emisión de comprobante de reserva con código único de seguimiento.

### 2.4 Control de Consumo
- Registro de ingreso efectivo (`check-in`) y cierre de uso (`check-out`) de la cancha.
- Medición de horas reales consumidas vs. horas reservadas, novedades de infraestructura y control de aforo/implementos.

### 2.5 Rol Administrador
- Supervisión global de la ocupación diaria y semanal de escenarios.
- Bloqueo preventivo de canchas por mantenimiento o eventos institucionales.
- Administración del catálogo de tarifas y generación de reportes consolidados de ingresos, horas de uso y demanda por tipo de usuario.

---

## 3. Integración con la Base de Datos Compartida (`DB_Yeison`)

- El módulo de escritorio **no duplica ni modifica la definición estructural** de la carpeta `DB_Yeison`.
- Toda comunicación de lectura/consumo e integración transaccional se realiza a través de `apis/conexion_bd.py` leyendo variables de entorno (`DB_ENGINE`, `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD`, `DB_SSL_MODE`, `DB_CONNECT_TIMEOUT`).
- La base compartida es **MySQL/MariaDB** (`sircd`). El acceso a sus tablas está en `apis/repositorio_sircd.py`; los estados de la BD se traducen así: `PENDIENTE` → Pendiente de pago, `CONFIRMADA`/`MODIFICADA` → Reservada, `COMPLETADA` → Finalizada, `CANCELADA` → Cancelada. El estado "En uso" (check-in) se controla en la app porque la BD no lo define.
- **Supabase (opcional):** con `DB_ENGINE=supabase` la app usa PostgreSQL. La carpeta `supabase/` contiene la conversión del esquema de `DB_Yeison/sircd.sql`, con las mismas tablas y columnas; si ese archivo cambia, hay que actualizarla.
- **Principio de seguridad:** Cero credenciales quemadas en el código fuente; el archivo `.env` local permanece excluido del control de versiones mediante `.gitignore`.
- En ausencia de driver o conectividad activa durante pruebas locales sin servidor, el adaptador expone diagnóstico controlado sin comprometer secretos.

---

## 4. Arquitectura Lógica por Capas (Desktop)

```
┌─────────────────────────────────────────────────────────────┐
│ Capa de Presentación (escritorio/main_app.py)               │
│  - Interfaz Desktop (CustomTkinter / PySide6 o JavaFX)      │
│  - Vistas: Login, Disponibilidad, Agendamiento, Admin       │
├─────────────────────────────────────────────────────────────┤
│ Capa de Dominio y Módulos Operativos                        │
│  - tarifas/gestion_tarifas.py   (Reglas de cobro)           │
│  - admin/supervision_admin.py   (Auditoría y control uso)   │
│  - reportes/generador_reportes.py (Consolidados CSV/texto)  │
├─────────────────────────────────────────────────────────────┤
│ Capa de Integración de Datos (apis/conexion_bd.py)          │
│  - Lectura segura de .env / variables de entorno            │
│  - Conexión desacoplada a BD compartida (DB_Yeison)         │
└─────────────────────────────────────────────────────────────┘
```

---

## 5. Estética Visual y Lineamientos de Interfaz

La interfaz de escritorio sigue un diseño sobrio, legible y orientado a productividad operativa:
- **Opciones tecnológicas admitidas:**
  - **Python:** `CustomTkinter` (tema claro/oscuro corporativo, tarjetas limpias y tipografía legible) o `PySide6` (Qt Widgets con QSS institucional, tablas de alta densidad y formularios validados), con respaldo estándar `tkinter` para entornos base.
  - **Java (alternativa compatible):** `JavaFX` con FXML y hojas de estilo CSS nativas de escritorio.
- **Criterios visuales:**
  - Barra lateral de navegación fija por rol (Operador / Administrador).
  - Grilla de horarios con código de color sobrio por estado (disponible, reservada, en uso, mantenimiento).
  - Indicadores claros de conexión a BD y validación inmediata de formularios antes de confirmar reservas.
