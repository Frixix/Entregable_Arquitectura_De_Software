# 🏟️ CanchasCUN (SIRCD) — Sistema de Reserva de Canchas Deportivas

Plataforma web para la gestión y reserva de escenarios deportivos universitarios, estandarizada visual y funcionalmente con la aplicación de escritorio **CanchasCUN** (paleta verde institucional `#245728`, `#112215`, `#a3c96e`, barra lateral oscura y diseño basado en tarjetas).

---

## ✨ Características Principales

* **Autenticación Split-Screen:** Inicio de sesión (`login.php`) y registro (`registro.php`) con diseño dividido en dos columnas, validaciones y manejo de sesiones en PHP.
* **Dashboard de Escenarios (`public/index.php`):** Visualización en tiempo real del estado de las canchas (*Disponible, Reservada, En uso, Mantenimiento*), tarifas (*Institucional / Externo*) e indicadores KPI.
* **Consulta y Reserva de Horarios (`disponibilidad.php` → `realizar_reserva.php`):** Filtrado por fecha con consultas preparadas y confirmación de reserva protegida mediante **transacciones SQL (`FOR UPDATE`)** para evitar dobles reservas.
* **Gestión de Mis Reservas (`mis_reservas.php`):**
  * Filtros dinámicos por pestañas (*Todas, Activas, Finalizadas, Canceladas*).
  * Tarjetas con código único (`RES-XXXX`) e ícono por deporte.
  * **Modal de confirmación personalizado** (sin `confirm()` nativo del navegador) para cancelar reservas pendientes.
* **Pasarela de Pago Simulada (`pago.php`):** Procesamiento de pago (*Tarjeta, Transferencia, Efectivo*) con actualización segura de estado y generación de comprobante/factura estilizada.
* **Módulo de Reportes (`reportes.php`):** Cálculo en tiempo real de reservas, horas reservadas, horas consumidas y recaudo estimado (excluyendo canceladas), gráficos con barras de progreso y **exportación directa a CSV**.
* **Panel de Administración (`admin_panel.php`):** Control exclusivo para el rol `ADMINISTRADOR` que permite supervisar todas las reservas y actualizar sus estados con protección **CSRF**.

---

## 📁 Estructura del Proyecto (`App_web`)

```text
App_web/
├── config/
│   ├── conexion.php                 # Conexión PDO a Supabase o MySQL, según el .env
│   ├── sesion.php                   # Sesiones de la web y del móvil
│   └── api.php                      # Respuestas JSON de la API
├── api/                             # Servicios para la aplicación móvil
├── public/
│   ├── css/
│   │   └── estilos.css              # Hoja de estilos unificada (CanchasCUN)
│   └── index.php                    # Dashboard principal (Escenarios deportivos)
└── src/
    ├── models/                      # Reglas de usuarios y reservas (web y API)
    ├── controllers/
    │   ├── cancelar_reserva.php     # Lógica de cancelación de reservas
    │   ├── cerrar_sesion.php        # Cierre seguro de sesión
    │   ├── pago.php                 # Pasarela simulada y factura
    │   ├── procesar_login.php       # Validación de credenciales
    │   ├── procesar_registro.php    # Registro de nuevos usuarios
    │   └── realizar_reserva.php     # Confirmación con transacción SQL
    └── views/
        ├── admin_panel.php          # Gestión de reservas (solo Administrador)
        ├── disponibilidad.php       # Consulta de horarios por fecha
        ├── login.php                # Inicio de sesión (split-screen)
        ├── mis_reservas.php         # Historial, filtros y modal de cancelación
        ├── registro.php             # Creación de cuenta (split-screen)
        └── reportes.php             # Métricas, barras de progreso y exportar CSV
```

---

## 🛠️ Requisitos e Instalación

1. **Servidor local:** XAMPP / WAMP / Laragon con **PHP 8.1+** y las extensiones `pdo_pgsql` (Supabase) o `pdo_mysql` (MySQL).
2. **Base de datos:** Asegúrate de tener creada e importada la base de datos **`sircd`** con las tablas `usuarios`, `canchas`, `horarios` y `reservas`, o el proyecto de Supabase con los scripts de `App Escritorio_Robinson/supabase`.
3. **Configuración:** Copia `.env.example` como `.env` y escribe los datos de conexión. Sin `.env` se usa MySQL local (`root`, sin contraseña).
4. **Ubicación:** Coloca el proyecto dentro de la carpeta pública del servidor (por ejemplo `htdocs/`).
5. **Acceso:** Abre en el navegador:
   ```text
   http://localhost/<ruta-de-tu-proyecto>/App_web/src/views/login.php
   ```

---

## 🔒 Seguridad Implementada

* **Consultas preparadas (PDO)** en todo el flujo para prevenir inyección SQL.
* **Transacciones con bloqueo (`FOR UPDATE`)** al confirmar reservas para evitar condiciones de carrera.
* **Tokens CSRF** en el cambio de estados del panel de administración (`admin_panel.php`).
* **Escape de salida HTML (`htmlspecialchars`)** para prevenir ataques XSS.
* **Control de sesiones y roles** (`ADMINISTRADOR` / usuario estándar) y redirecciones migradas completamente de `.html` a `.php`.
* **Cabeceras anti-caché** en vistas protegidas y versionado de CSS (`?v=`) para reflejar cambios de diseño al instante.

---

## 🔄 Historial de Actualizaciones Recientes

* **Estandarización visual completa** con `CanchasCUN`: sidebar oscuro fijo, tarjetas KPI con indicadores de color, tablas modernas y diseño responsivo.
* **Migración de vistas legacy** (`disponibilidad.php`, `mis_reservas.php`, `registro.php`, `realizar_reserva.php`, `pago.php` y `admin_panel.php`) al nuevo layout unificado.
* **Corrección de rutas antiguas** (ej. redirección `login.html` → `login.php` en `disponibilidad.php`).
* **Nuevo módulo `reportes.php`** con cálculo de métricas en tiempo real y descarga de reporte en `.csv` compatible con Excel (UTF-8 con BOM).
* **Modal personalizado de cancelación** en `mis_reservas.php` con cierre por botón, clic externo o tecla `Esc`.