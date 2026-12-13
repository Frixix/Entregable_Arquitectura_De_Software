-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 13-12-2026 a las 02:32:52
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `sircd`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `canchas`
--

CREATE TABLE `canchas` (
  `id_cancha` int(10) UNSIGNED NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `deporte` varchar(60) NOT NULL,
  `tarifa` decimal(10,2) NOT NULL DEFAULT 0.00,
  `estado` enum('DISPONIBLE','MANTENIMIENTO','INACTIVA') NOT NULL DEFAULT 'DISPONIBLE',
  `restricciones` text DEFAULT NULL,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp(),
  `actualizado_en` datetime DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `canchas`
--

INSERT INTO `canchas` (`id_cancha`, `nombre`, `deporte`, `tarifa`, `estado`, `restricciones`, `creado_en`, `actualizado_en`) VALUES
(1, 'Cancha Multiple A', 'Microfutbol / Baloncesto', 35000.00, 'DISPONIBLE', 'Calzado deportivo limpio obligatorio; no ingreso de alimentos.', '2026-12-10 22:12:56', NULL),
(2, 'Cancha Sintetica Norte', 'Futbol 5', 60000.00, 'DISPONIBLE', 'Guayos de multitaco permitidos; no taches metalicos.', '2026-12-10 22:12:56', NULL),
(3, 'Coliseo Voleibol 1', 'Voleibol', 25000.00, 'MANTENIMIENTO', 'En revision de piso y malla; no disponible para reservas.', '2026-12-10 22:12:56', NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `comprobantes`
--

CREATE TABLE `comprobantes` (
  `id_comprobante` int(10) UNSIGNED NOT NULL,
  `id_pago` int(10) UNSIGNED NOT NULL,
  `codigo_comprobante` varchar(60) NOT NULL,
  `emitido_en` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `comprobantes`
--

INSERT INTO `comprobantes` (`id_comprobante`, `id_pago`, `codigo_comprobante`, `emitido_en`) VALUES
(1, 1, 'COMP-2026-000001', '2026-12-10 22:12:56');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `descuentos_usuarios`
--

CREATE TABLE `descuentos_usuarios` (
  `id_descuento` int(10) UNSIGNED NOT NULL,
  `codigo_descuento` varchar(40) NOT NULL,
  `nombre` varchar(100) NOT NULL,
  `tipo_usuario_aplicable` enum('USUARIO','EXTERNO','TODOS') NOT NULL DEFAULT 'USUARIO',
  `id_cancha` int(10) UNSIGNED DEFAULT NULL,
  `deporte` varchar(60) DEFAULT NULL,
  `tipo_descuento` enum('PORCENTAJE','MONTO_FIJO') NOT NULL DEFAULT 'PORCENTAJE',
  `valor_descuento` decimal(10,2) NOT NULL,
  `fecha_inicio` date NOT NULL,
  `fecha_fin` date NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT 1,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp(),
  `actualizado_en` datetime DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `descuentos_usuarios`
--

INSERT INTO `descuentos_usuarios` (`id_descuento`, `codigo_descuento`, `nombre`, `tipo_usuario_aplicable`, `id_cancha`, `deporte`, `tipo_descuento`, `valor_descuento`, `fecha_inicio`, `fecha_fin`, `activo`, `creado_en`, `actualizado_en`) VALUES
(1, 'DESC-USR-50', 'Descuento 50% Usuarios Registrados', 'USUARIO', NULL, NULL, 'PORCENTAJE', 50.00, '2026-01-01', '2026-12-31', 1, '2026-12-10 22:12:56', NULL),
(2, 'DESC-FUT5-10K', 'Bono $10.000 Futbol 5', 'USUARIO', 2, 'Futbol 5', 'MONTO_FIJO', 10000.00, '2026-01-01', '2026-12-31', 1, '2026-12-10 22:12:56', NULL);

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `historial_reservas`
--

CREATE TABLE `historial_reservas` (
  `id_historial` bigint(20) UNSIGNED NOT NULL,
  `id_reserva` int(10) UNSIGNED NOT NULL,
  `estado_anterior` enum('PENDIENTE','CONFIRMADA','MODIFICADA','CANCELADA','COMPLETADA') DEFAULT NULL,
  `estado_nuevo` enum('PENDIENTE','CONFIRMADA','MODIFICADA','CANCELADA','COMPLETADA') NOT NULL,
  `detalle` varchar(255) DEFAULT NULL,
  `registrado_en` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `historial_reservas`
--

INSERT INTO `historial_reservas` (`id_historial`, `id_reserva`, `estado_anterior`, `estado_nuevo`, `detalle`, `registrado_en`) VALUES
(1, 1, NULL, 'PENDIENTE', 'Reserva creada con descuento aplicable a usuario', '2026-12-10 22:12:56'),
(2, 1, 'PENDIENTE', 'CONFIRMADA', 'Pago aprobado y comprobante generado', '2026-12-10 22:12:56'),
(3, 2, NULL, 'PENDIENTE', 'Reserva creada para usuario externo sin descuento', '2026-12-10 22:12:56');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `horarios`
--

CREATE TABLE `horarios` (
  `id_horario` int(10) UNSIGNED NOT NULL,
  `id_cancha` int(10) UNSIGNED NOT NULL,
  `hora_inicio` time NOT NULL,
  `hora_fin` time NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT 1,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `horarios`
--

INSERT INTO `horarios` (`id_horario`, `id_cancha`, `hora_inicio`, `hora_fin`, `activo`, `creado_en`) VALUES
(1, 1, '08:00:00', '09:00:00', 1, '2026-12-10 22:12:56'),
(2, 1, '09:00:00', '10:00:00', 1, '2026-12-10 22:12:56'),
(3, 1, '16:00:00', '17:00:00', 1, '2026-12-10 22:12:56'),
(4, 2, '17:00:00', '18:00:00', 1, '2026-12-10 22:12:56'),
(5, 2, '18:00:00', '19:00:00', 1, '2026-12-10 22:12:56'),
(6, 3, '10:00:00', '11:00:00', 1, '2026-12-10 22:12:56');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `pagos`
--

CREATE TABLE `pagos` (
  `id_pago` int(10) UNSIGNED NOT NULL,
  `id_reserva` int(10) UNSIGNED NOT NULL,
  `monto` decimal(10,2) NOT NULL,
  `pasarela_pago` varchar(80) NOT NULL,
  `referencia_transaccion` varchar(120) DEFAULT NULL,
  `estado_pago` enum('PENDIENTE','APROBADO','RECHAZADO','REEMBOLSADO') NOT NULL DEFAULT 'PENDIENTE',
  `fecha_pago` datetime DEFAULT NULL,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `pagos`
--

INSERT INTO `pagos` (`id_pago`, `id_reserva`, `monto`, `pasarela_pago`, `referencia_transaccion`, `estado_pago`, `fecha_pago`, `creado_en`) VALUES
(1, 1, 17500.00, 'Pasarela de Pagos', 'TXN-20261212-0001', 'APROBADO', '2026-12-10 10:15:00', '2026-12-10 22:12:56'),
(2, 2, 60000.00, 'Pasarela de Pagos', 'TXN-20261212-0002', 'PENDIENTE', NULL, '2026-12-10 22:12:56');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `reservas`
--

CREATE TABLE `reservas` (
  `id_reserva` int(10) UNSIGNED NOT NULL,
  `id_usuario` int(10) UNSIGNED NOT NULL,
  `id_cancha` int(10) UNSIGNED NOT NULL,
  `id_horario` int(10) UNSIGNED NOT NULL,
  `id_descuento` int(10) UNSIGNED DEFAULT NULL,
  `fecha_reserva` date NOT NULL,
  `tarifa_base` decimal(10,2) NOT NULL DEFAULT 0.00,
  `valor_descuento` decimal(10,2) NOT NULL DEFAULT 0.00,
  `monto_final` decimal(10,2) NOT NULL DEFAULT 0.00,
  `estado` enum('PENDIENTE','CONFIRMADA','MODIFICADA','CANCELADA','COMPLETADA') NOT NULL DEFAULT 'PENDIENTE',
  `motivo_cancelacion` varchar(255) DEFAULT NULL,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp(),
  `actualizado_en` datetime DEFAULT NULL ON UPDATE current_timestamp(),
  `metodo_pago` varchar(50) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Volcado de datos para la tabla `reservas`
--

INSERT INTO `reservas` (`id_reserva`, `id_usuario`, `id_cancha`, `id_horario`, `id_descuento`, `fecha_reserva`, `tarifa_base`, `valor_descuento`, `monto_final`, `estado`, `motivo_cancelacion`, `creado_en`, `actualizado_en`, `metodo_pago`) VALUES
(1, 2, 1, 1, 1, '2026-12-12', 35000.00, 17500.00, 17500.00, 'CONFIRMADA', NULL, '2026-12-10 22:12:56', NULL, NULL),
(2, 4, 2, 5, NULL, '2026-12-12', 60000.00, 0.00, 60000.00, 'CANCELADA', 'Cancelacion solicitada por el usuario dentro del plazo', '2026-12-10 22:12:56', '2026-12-10 22:20:32', NULL),
(3, 5, 1, 1, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CANCELADA', NULL, '2026-12-12 19:50:54', '2026-12-12 20:07:13', NULL),
(4, 5, 1, 1, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 19:52:23', '2026-12-12 20:07:09', NULL),
(5, 5, 2, 4, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 19:53:28', '2026-12-12 20:07:07', NULL),
(6, 5, 1, 2, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 20:06:54', '2026-12-12 20:07:05', NULL),
(7, 5, 2, 5, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CANCELADA', NULL, '2026-12-12 20:22:29', '2026-12-12 20:23:03', NULL),
(8, 5, 2, 5, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CANCELADA', NULL, '2026-12-12 20:23:34', '2026-12-12 20:23:40', NULL),
(9, 5, 2, 5, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CANCELADA', NULL, '2026-12-12 20:23:47', '2026-12-12 20:24:28', NULL),
(10, 5, 1, 3, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 20:23:54', '2026-12-12 20:27:47', 'Tarjeta'),
(11, 5, 1, 1, NULL, '2026-12-14', 0.00, 0.00, 0.00, 'CANCELADA', NULL, '2026-12-12 20:24:12', '2026-12-12 20:24:19', NULL),
(12, 5, 2, 5, NULL, '2026-12-13', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 20:27:27', '2026-12-12 20:27:39', 'Transferencia Bancaria'),
(13, 5, 1, 1, NULL, '2026-12-14', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 20:28:43', '2026-12-12 20:31:04', 'Efectivo'),
(14, 5, 1, 3, NULL, '2026-12-14', 0.00, 0.00, 0.00, 'CONFIRMADA', NULL, '2026-12-12 20:31:42', '2026-12-12 20:31:47', 'Tarjeta');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id_usuario` int(10) UNSIGNED NOT NULL,
  `tipo_usuario` enum('USUARIO','ADMINISTRADOR','EXTERNO') NOT NULL DEFAULT 'USUARIO',
  `codigo_usuario` varchar(40) DEFAULT NULL,
  `nombre_completo` varchar(140) NOT NULL,
  `correo` varchar(150) NOT NULL,
  `telefono` varchar(30) DEFAULT NULL,
  `password_hash` varchar(255) NOT NULL,
  `activo` tinyint(1) NOT NULL DEFAULT 1,
  `creado_en` datetime NOT NULL DEFAULT current_timestamp(),
  `actualizado_en` datetime DEFAULT NULL ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id_usuario`, `tipo_usuario`, `codigo_usuario`, `nombre_completo`, `correo`, `telefono`, `password_hash`, `activo`, `creado_en`, `actualizado_en`) VALUES
(1, 'ADMINISTRADOR', 'ADM-001', 'Administrador General', 'admin@sircd.local', '3001112233', '$2y$10$EjemploHashAdminSeguridadLocal12345678901234567890', 1, '2026-12-10 22:12:56', NULL),
(2, 'USUARIO', 'USR-202601', 'Laura Sofia Martinez', 'laura.martinez@sircd.local', '3002223344', '$2y$10$EjemploHashUsuario1SeguridadLocal1234567890123456', 1, '2026-12-10 22:12:56', NULL),
(3, 'USUARIO', 'USR-202602', 'Mateo Andres Rojas', 'mateo.rojas@sircd.local', '3003334455', '$2y$10$EjemploHashUsuario2SeguridadLocal1234567890123456', 1, '2026-12-10 22:12:56', NULL),
(4, 'EXTERNO', NULL, 'Carlos Eduardo Velez', 'carlos.velez@correo.com', '3004445566', '$2y$10$EjemploHashExternoSeguridadLocal12345678901234567', 1, '2026-12-10 22:12:56', NULL),
(5, 'ADMINISTRADOR', 'USR-20261213-4978', 'Diosenel Chinchilla Garcia', 'diosenelchinchilla@gmail.com', '3017201088', '$2y$10$AL8hSp5JWYJ/BGDNGdKYkO6D2sWQUYdRlss97PsSqEitim.2BxoxK', 1, '2026-12-12 19:33:13', '2026-12-12 20:05:35');

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `canchas`
--
ALTER TABLE `canchas`
  ADD PRIMARY KEY (`id_cancha`),
  ADD UNIQUE KEY `nombre` (`nombre`),
  ADD KEY `idx_canchas_deporte_estado` (`deporte`,`estado`);

--
-- Indices de la tabla `comprobantes`
--
ALTER TABLE `comprobantes`
  ADD PRIMARY KEY (`id_comprobante`),
  ADD UNIQUE KEY `id_pago` (`id_pago`),
  ADD UNIQUE KEY `codigo_comprobante` (`codigo_comprobante`);

--
-- Indices de la tabla `descuentos_usuarios`
--
ALTER TABLE `descuentos_usuarios`
  ADD PRIMARY KEY (`id_descuento`),
  ADD UNIQUE KEY `codigo_descuento` (`codigo_descuento`),
  ADD KEY `fk_descuentos_cancha` (`id_cancha`),
  ADD KEY `idx_descuentos_vigencia` (`activo`,`tipo_usuario_aplicable`,`fecha_inicio`,`fecha_fin`);

--
-- Indices de la tabla `historial_reservas`
--
ALTER TABLE `historial_reservas`
  ADD PRIMARY KEY (`id_historial`),
  ADD KEY `idx_historial_reserva_fecha` (`id_reserva`,`registrado_en`);

--
-- Indices de la tabla `horarios`
--
ALTER TABLE `horarios`
  ADD PRIMARY KEY (`id_horario`),
  ADD UNIQUE KEY `uq_horario_cancha_tramo` (`id_cancha`,`hora_inicio`,`hora_fin`);

--
-- Indices de la tabla `pagos`
--
ALTER TABLE `pagos`
  ADD PRIMARY KEY (`id_pago`),
  ADD UNIQUE KEY `referencia_transaccion` (`referencia_transaccion`),
  ADD KEY `idx_pagos_reserva_estado` (`id_reserva`,`estado_pago`);

--
-- Indices de la tabla `reservas`
--
ALTER TABLE `reservas`
  ADD PRIMARY KEY (`id_reserva`),
  ADD KEY `fk_reservas_horario` (`id_horario`),
  ADD KEY `fk_reservas_descuento` (`id_descuento`),
  ADD KEY `idx_reservas_disponibilidad` (`id_cancha`,`fecha_reserva`,`id_horario`,`estado`),
  ADD KEY `idx_reservas_usuario_fecha` (`id_usuario`,`fecha_reserva`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id_usuario`),
  ADD UNIQUE KEY `correo` (`correo`),
  ADD UNIQUE KEY `codigo_usuario` (`codigo_usuario`),
  ADD KEY `idx_usuarios_rol_activo` (`tipo_usuario`,`activo`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `canchas`
--
ALTER TABLE `canchas`
  MODIFY `id_cancha` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `comprobantes`
--
ALTER TABLE `comprobantes`
  MODIFY `id_comprobante` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `descuentos_usuarios`
--
ALTER TABLE `descuentos_usuarios`
  MODIFY `id_descuento` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `historial_reservas`
--
ALTER TABLE `historial_reservas`
  MODIFY `id_historial` bigint(20) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de la tabla `horarios`
--
ALTER TABLE `horarios`
  MODIFY `id_horario` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=7;

--
-- AUTO_INCREMENT de la tabla `pagos`
--
ALTER TABLE `pagos`
  MODIFY `id_pago` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `reservas`
--
ALTER TABLE `reservas`
  MODIFY `id_reserva` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=15;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id_usuario` int(10) UNSIGNED NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `comprobantes`
--
ALTER TABLE `comprobantes`
  ADD CONSTRAINT `fk_comprobantes_pago` FOREIGN KEY (`id_pago`) REFERENCES `pagos` (`id_pago`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `descuentos_usuarios`
--
ALTER TABLE `descuentos_usuarios`
  ADD CONSTRAINT `fk_descuentos_cancha` FOREIGN KEY (`id_cancha`) REFERENCES `canchas` (`id_cancha`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Filtros para la tabla `historial_reservas`
--
ALTER TABLE `historial_reservas`
  ADD CONSTRAINT `fk_historial_reserva` FOREIGN KEY (`id_reserva`) REFERENCES `reservas` (`id_reserva`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `horarios`
--
ALTER TABLE `horarios`
  ADD CONSTRAINT `fk_horarios_cancha` FOREIGN KEY (`id_cancha`) REFERENCES `canchas` (`id_cancha`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `pagos`
--
ALTER TABLE `pagos`
  ADD CONSTRAINT `fk_pagos_reserva` FOREIGN KEY (`id_reserva`) REFERENCES `reservas` (`id_reserva`) ON UPDATE CASCADE;

--
-- Filtros para la tabla `reservas`
--
ALTER TABLE `reservas`
  ADD CONSTRAINT `fk_reservas_cancha` FOREIGN KEY (`id_cancha`) REFERENCES `canchas` (`id_cancha`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_reservas_descuento` FOREIGN KEY (`id_descuento`) REFERENCES `descuentos_usuarios` (`id_descuento`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_reservas_horario` FOREIGN KEY (`id_horario`) REFERENCES `horarios` (`id_horario`) ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_reservas_usuario` FOREIGN KEY (`id_usuario`) REFERENCES `usuarios` (`id_usuario`) ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
