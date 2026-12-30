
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

La aplicación está organizada por paquetes. Los repositorios de `data` consultan la API de `App_web/api`, que trabaja sobre la base compartida en Supabase. La aplicación nunca se conecta directamente a la base de datos.

La dirección de la API se define en `Android/gradle.properties`, en `sircd.apiUrl`. Al iniciar sesión, el servidor entrega un identificador que se envía en la cabecera `X-Sesion`.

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

- Capa de datos contra la API y Supabase: inicio de sesión, precios, disponibilidad, reserva, rechazo de una reserva repetida, cancelación y pago.

## 8. Limitaciones actuales

- Los pagos no utilizan una pasarela bancaria real.
- La aplicación necesita conexión a internet.
- Falta revisar las pantallas en un teléfono con la API publicada.
