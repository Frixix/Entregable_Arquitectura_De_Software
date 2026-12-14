```
# 🏟️ SIRCD - Sistema de Reserva de Canchas Deportivas
## 📌 Módulo Web

### 📋 Descripción
Este módulo corresponde a la **aplicación web** del sistema SIRCD, desarrollado en **PHP, HTML y CSS**. Permite a los usuarios registrarse, iniciar sesión, consultar la disponibilidad de las canchas deportivas, realizar reservas, cancelarlas, simular el pago con factura ficticia, visualizar sus reservas y al administrador gestionar todas las reservas del sistema.

### 🛠️ Tecnologías utilizadas
- **PHP**: Lógica del sistema y conexión a la base de datos
- **HTML**: Estructura de las páginas
- **CSS**: Diseño y estilos
- **MySQL**: Base de datos
- **XAMPP**: Servidor local para ejecutar PHP

### 📂 Ruta del proyecto
```

C:\xampp\htdocs\ACA ARQUITECTURA DE SOFTWARE\Entregable_Arquitectura_De_Software\App web

```

### 📂 Estructura de archivos
```

App web/
┣ login.html
┣ registro.html
┣ procesar_login.php
┣ procesar_registro.php
┣ conexion.php
┣ cerrar_sesion.php
┣ index.php
┣ disponibilidad.php
┣ realizar_reserva.php
┣ mis_reservas.php
┣ cancelar_reserva.php
┣ pago.php
┣ admin_panel.php
┣ estilos.css
┗ README.md

```

### ✨ Funcionalidades
#### 👤 Usuario normal
- Registrarse en el sistema
- Iniciar y cerrar sesión
- Consultar disponibilidad de canchas por fecha
- Realizar reservas (con validación para evitar duplicados)
- Cancelar reservas que se encuentren en estado PENDIENTE
- Simular el pago de la reserva con generación de factura ficticia:
  - 💳 Tarjeta de Crédito / Débito
  - 🏦 Transferencia Bancaria
  - 💵 Efectivo (Ventanilla / Banco)
- Visualizar las reservas realizadas

#### ⚙️ Administrador
- Todas las funciones del usuario normal
- Visualizar **todas** las reservas del sistema
- Cambiar el estado de las reservas (PENDIENTE, CONFIRMADA, COMPLETADA, CANCELADA)

### 🧪 ¿Cómo probarlo localmente?
1. Abrir el panel de XAMPP y encender **Apache** y **MySQL**
2. Crear la base de datos `sircd` en phpMyAdmin
3. Importar el archivo `.sql` de la base de datos
4. Agregar el campo `metodo_pago` a la tabla `reservas` con:
```sql
ALTER TABLE reservas ADD COLUMN metodo_pago VARCHAR(50) NULL;
```

5. Abrir el navegador con la dirección:

```
http://localhost/ACA%20ARQUITECTURA%20DE%20SOFTWARE/Entregable_Arquitectura_De_Software/App%20web/login.html
```

6. Para crear un administrador: registrar un usuario normalmente y luego cambiar su `tipo_usuario` a `ADMINISTRADOR` directamente en la tabla `usuarios` desde phpMyAdmin.