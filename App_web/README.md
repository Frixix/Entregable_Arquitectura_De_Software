# 🏟️ SIRCD - Sistema de Reserva de Canchas Deportivas
## 📌 Módulo Web

### 📋 Descripción
Este módulo corresponde a la **aplicación web** del sistema SIRCD, desarrollado en **PHP, HTML y CSS**. Permite a los usuarios registrarse, iniciar sesión, consultar la disponibilidad de las canchas deportivas, realizar reservas, cancelarlas, simular el pago con factura ficticia, visualizar sus reservas y al administrador gestionar todas las reservas del sistema.

### 🛠️ Tecnologías utilizadas
- **PHP**: Lógica del sistema y conexión a la base de datos (consultas preparadas y `password_hash`/`password_verify`)
- **HTML5**: Estructura de las páginas
- **CSS3**: Diseño y estilos centralizados con variables CSS
- **MySQL**: Base de datos relacional
- **XAMPP**: Servidor local para ejecutar Apache y MySQL

### 📂 Ruta recomendada del proyecto
```text
C:\xampp\htdocs\sircd\
```
*(Se recomienda evitar espacios en el nombre de las carpetas para no generar `%20` en las URLs).*

### 📂 Estructura de archivos
```text
App_web_organizado/
├── config/
│   └── conexion.php           # Conexión a MySQL y configuración de sesión
├── public/
│   ├── index.php              # Menú principal (Dashboard)
│   ├── css/
│   │   └── estilos.css        # Estilos globales centralizados
│   └── js/
├── src/
│   ├── controllers/
│   │   ├── cancelar_reserva.php
│   │   ├── cerrar_sesion.php
│   │   ├── pago.php
│   │   ├── procesar_login.php
│   │   ├── procesar_registro.php
│   │   └── realizar_reserva.php
│   ├── models/
│   └── views/
│       ├── admin_panel.php
│       ├── disponibilidad.php
│       ├── login.php
│       ├── mis_reservas.php
│       └── registro.php
├── database/
│   └── schema.sql             # Script de la base de datos (por incluir)
└── README.md
```

### ✨ Funcionalidades
#### 👤 Usuario normal
- Registrarse en el sistema con contraseñas cifradas (`password_hash`)
- Iniciar y cerrar sesión de forma segura
- Consultar disponibilidad de canchas por fecha
- Realizar reservas con transacciones para evitar duplicados
- Cancelar reservas que se encuentren en estado `PENDIENTE`
- Simular el pago de la reserva con generación de factura ficticia:
  - 💳 Tarjeta de Crédito / Débito
  - 🏦 Transferencia Bancaria
  - 💵 Efectivo (Ventanilla / Banco)
- Visualizar el historial de reservas realizadas

#### ⚙️ Administrador
- Todas las funciones del usuario normal
- Visualizar **todas** las reservas del sistema
- Cambiar el estado de las reservas (`PENDIENTE`, `CONFIRMADA`, `COMPLETADA`, `CANCELADA`) con protección CSRF

### 🧪 ¿Cómo probarlo localmente?
1. Abrir el panel de **XAMPP** y encender **Apache** y **MySQL**.
2. Crear la base de datos `sircd` en **phpMyAdmin**.
3. Importar el archivo `.sql` de la base de datos (ubicado idealmente en `database/schema.sql`).
4. Si tu tabla `reservas` aún no tiene el campo `metodo_pago`, ejecutar:
   ```sql
   ALTER TABLE reservas ADD COLUMN metodo_pago VARCHAR(50) NULL;
   ```
5. Abrir el navegador en:
   ```text
   http://localhost/sircd/src/views/login.php
   ```
6. **Crear usuarios y administrador:**
   - Registra un usuario desde `registro.php` para que su contraseña se almacene con un hash válido compatible con `password_verify()`.
   - Para otorgar permisos de administrador, cambia el campo `tipo_usuario` a `ADMINISTRADOR` en la tabla `usuarios` desde phpMyAdmin.