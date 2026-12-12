
# ReservaCanchas — Aplicación Móvil

**Proyecto:** Sistema Integrado de Reserva de Canchas Deportivas (SIRCD).

**Materia:** Arquitectura de Software — CUN.

**Responsable:** Oscar.

## 1. Descripción

ReservaCanchas es el módulo móvil del Sistema Integrado de Reserva de Canchas Deportivas. Su propósito es facilitar la consulta de escenarios deportivos y la gestión de reservas desde dispositivos Android.

## 2. Objetivo

Desarrollar una aplicación móvil que permita a los usuarios acceder a los servicios de reserva de canchas deportivas.

## 3. Tecnologías utilizadas

- Android Studio.
- Kotlin.
- Jetpack Compose.
- Android SDK.

## 4. Estructura del proyecto

- `data`: gestión de datos.
- `models`: modelos de información.
- `navigation`: navegación entre pantallas.
- `screens`: interfaces de usuario.
- `ui.theme`: configuración visual.

## 5. Funcionalidades previstas

- Inicio de sesión.
- Consulta de canchas.
- Consulta de disponibilidad.
- Gestión de reservas.
- Consulta de reservas realizadas.

## 6. Integración

La aplicación móvil se integrará con los componentes compartidos del sistema SIRCD, siguiendo los acuerdos técnicos definidos por el equipo.

## 7. Aspectos pendientes

- Estructura definitiva de la base de datos.
- Definición de la API y mecanismo de integración.
- Paleta de colores y logotipo.
- Perfiles y permisos de usuario.

## 8. Avances del desarrollo móvil

### Primera versión funcional

Se ha creado la estructura inicial de la aplicación móvil ReservaCanchas utilizando Android Studio, Kotlin y Jetpack Compose.

**Actividades realizadas:**

- Creación del proyecto Android.
- Organización de paquetes: data, models, navigation y screens.
- Desarrollo de la pantalla principal (HomeScreen).
- Creación de la pantalla de consulta de canchas (CanchasScreen).
- Implementación de navegación entre ambas pantallas.
- Configuración de un emulador Pixel 6 para realizar pruebas.

### Pruebas realizadas

- Compilación exitosa del proyecto.
- Instalación y ejecución en el emulador Android.
- Verificación del acceso a la pantalla de consulta de canchas.
- Verificación del regreso a la pantalla principal.

### Estado actual

La aplicación cuenta con dos pantallas funcionales y navegación básica.

**Próximas actividades:**

- Incorporar tarjetas visuales de escenarios deportivos.
- Desarrollar la consulta de disponibilidad.
- Implementar la gestión de reservas.
- Definir la integración con los componentes compartidos del sistema SIRCD.
- Aplicar la identidad visual acordada por el equipo.

