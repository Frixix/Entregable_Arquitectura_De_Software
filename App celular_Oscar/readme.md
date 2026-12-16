
# ReservaCanchas — Aplicación Móvil Android

**Proyecto:** Sistema Integrado de Reserva de Canchas Deportivas (SIRCD)  
**Asignatura:** Arquitectura de Software — CUN  
**Responsable:** Oscar  
**Tecnologías:** Android Studio 2026.2.3, Kotlin, Jetpack Compose y Android SDK.

## 1. Descripción

ReservaCanchas es el módulo móvil del Sistema Integrado de Reserva de Canchas Deportivas (SIRCD). Permite consultar escenarios deportivos, revisar disponibilidad y gestionar reservas desde dispositivos Android.

## 2. Objetivo

Desarrollar una aplicación móvil que facilite el acceso a los servicios de reserva de escenarios deportivos, mediante una interfaz intuitiva y organizada.

## 3. Tecnologías utilizadas

- Android Studio 2026.2.3.
- Kotlin.
- Jetpack Compose.
- Material Design 3.
- Android SDK.

## 4. Estructura del proyecto

- `data`: repositorios y gestión de datos.
- `models`: modelos de información.
- `navigation`: organización de la navegación.
- `screens`: pantallas de la aplicación.
- `ui.theme`: configuración de colores y estilos visuales.

## 5. Funcionalidades implementadas

### Autenticación y usuarios
- Inicio de sesión.
- Validación de correo y contraseña.
- Mostrar y ocultar contraseña.
- Registro de usuarios.
- Validación de correo duplicado.
- Menús diferenciados por tipo de usuario.
- Consulta del perfil.

### Gestión deportiva
- Consulta de canchas.
- Visualización de tarifas y restricciones.
- Consulta de disponibilidad.
- Selección de fechas y horarios.
- Gestión de reservas.
- Consulta del historial.
- Cancelación de reservas.

### Pagos y comprobantes
- Selección de tarjeta, transferencia y efectivo.
- Registro de pagos simulados.
- Identificación de pagos aprobados y pendientes.
- Generación visual de comprobantes.
- Visualización de valores y estados de reserva.

## 6. Arquitectura e integración

La aplicación está organizada por paquetes y utiliza repositorios locales para las operaciones de demostración.

La base de datos compartida del proyecto es `sircd`, desarrollada en MariaDB 10.4.32.

La integración definitiva se realizará mediante una API REST común, respetando la estructura de datos y los acuerdos establecidos por el equipo.

El módulo Android no debe conectarse directamente a MariaDB ni crear una base de datos paralela.

## 7. Estado de las pruebas

Se han realizado pruebas locales de:

- Inicio de sesión con usuarios de demostración.
- Registro de usuarios nuevos.
- Rechazo de correos duplicados.
- Consulta de canchas y disponibilidad.
- Consulta y cancelación de reservas.
- Selección de los tres métodos de pago.
- Visualización de comprobantes.
- Identificación de pagos pendientes y aprobados.
- Compilación de las pantallas principales.

## 8. Limitaciones actuales

- Los datos de usuarios y reservas se gestionan mediante repositorios locales de demostración.
- Los pagos no utilizan una pasarela bancaria real.
- La persistencia definitiva depende del backend y de MariaDB.
- La autenticación segura mediante el backend está pendiente.
- La integración con los módulos web y de escritorio está pendiente de pruebas.

## 9. Actividades pendientes

1. Completar las validaciones de seguridad de contraseñas.
2. Confirmar la disponibilidad de la API REST.
3. Coordinar los endpoints y contratos de datos con el responsable de la base de datos.
4. Integrar el inicio de sesión y registro con el backend.
5. Conectar las operaciones de canchas y reservas.
6. Implementar la persistencia de pagos y comprobantes.
7. Realizar pruebas de integración con los módulos web y de escritorio.
8. Sincronizar y validar los cambios finales en GitHub.

## 10. Estado del módulo

El módulo móvil cuenta con una interfaz funcional y pruebas locales de sus principales operaciones. Se encuentra pendiente la integración definitiva con el backend y la base de datos compartida SIRCD.

**Responsable del módulo móvil:** Oscar.
