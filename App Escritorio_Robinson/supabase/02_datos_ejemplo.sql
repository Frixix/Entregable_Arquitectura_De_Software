-- SIRCD: datos de ejemplo para Supabase (opcional). Ejecutar después de 01_esquema.sql.
-- Salen de DB_Yeison/sircd.sql. La cuenta 5 del original era de una persona real:
-- aquí va con datos ficticios. Las horas del original son de Colombia (UTC-5).
-- Ninguna de estas cuentas sirve para iniciar sesión; para eso usa 03_cuentas_prueba.sql.

begin;
set local time zone 'America/Bogota';

insert into usuarios (id_usuario, tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo, creado_en, actualizado_en) values
(1, 'ADMINISTRADOR', 'ADM-001', 'Administrador General', 'admin@sircd.local', '3001112233', '$2y$10$EjemploHashAdminSeguridadLocal12345678901234567890', 1, '2026-12-10 22:12:56', NULL),
(2, 'USUARIO', 'USR-202601', 'Laura Sofia Martinez', 'laura.martinez@sircd.local', '3002223344', '$2y$10$EjemploHashUsuario1SeguridadLocal1234567890123456', 1, '2026-12-10 22:12:56', NULL),
(3, 'USUARIO', 'USR-202602', 'Mateo Andres Rojas', 'mateo.rojas@sircd.local', '3003334455', '$2y$10$EjemploHashUsuario2SeguridadLocal1234567890123456', 1, '2026-12-10 22:12:56', NULL),
(4, 'EXTERNO', NULL, 'Carlos Eduardo Velez', 'carlos.velez@correo.com', '3004445566', '$2y$10$EjemploHashExternoSeguridadLocal12345678901234567', 1, '2026-12-10 22:12:56', NULL),
(5, 'ADMINISTRADOR', 'ADM-DEMO', 'Administrador Demo', 'admin.demo@sircd.local', '3000000000', 'SIN-ACCESO', 1, '2026-12-12 19:33:13', '2026-12-12 20:05:35');

insert into canchas (id_cancha, nombre, deporte, tarifa, estado, restricciones, creado_en, actualizado_en) values
(1, 'Cancha Multiple A', 'Microfutbol / Baloncesto', 35000.00, 'DISPONIBLE', 'Calzado deportivo limpio obligatorio; no ingreso de alimentos.', '2026-12-10 22:12:56', NULL),
(2, 'Cancha Sintetica Norte', 'Futbol 5', 60000.00, 'DISPONIBLE', 'Guayos de multitaco permitidos; no taches metalicos.', '2026-12-10 22:12:56', NULL),
(3, 'Coliseo Voleibol 1', 'Voleibol', 25000.00, 'MANTENIMIENTO', 'En revision de piso y malla; no disponible para reservas.', '2026-12-10 22:12:56', NULL);

insert into horarios (id_horario, id_cancha, hora_inicio, hora_fin, activo, creado_en) values
(1, 1, '08:00:00', '09:00:00', 1, '2026-12-10 22:12:56'),
(2, 1, '09:00:00', '10:00:00', 1, '2026-12-10 22:12:56'),
(3, 1, '16:00:00', '17:00:00', 1, '2026-12-10 22:12:56'),
(4, 2, '17:00:00', '18:00:00', 1, '2026-12-10 22:12:56'),
(5, 2, '18:00:00', '19:00:00', 1, '2026-12-10 22:12:56'),
(6, 3, '10:00:00', '11:00:00', 1, '2026-12-10 22:12:56');

insert into descuentos_usuarios (id_descuento, codigo_descuento, nombre, tipo_usuario_aplicable, id_cancha, deporte, tipo_descuento, valor_descuento, fecha_inicio, fecha_fin, activo, creado_en, actualizado_en) values
(1, 'DESC-USR-50', 'Descuento 50% Usuarios Registrados', 'USUARIO', NULL, NULL, 'PORCENTAJE', 50.00, '2026-01-01', '2026-12-31', 1, '2026-12-10 22:12:56', NULL),
(2, 'DESC-FUT5-10K', 'Bono $10.000 Futbol 5', 'USUARIO', 2, 'Futbol 5', 'MONTO_FIJO', 10000.00, '2026-01-01', '2026-12-31', 1, '2026-12-10 22:12:56', NULL);

insert into reservas (id_reserva, id_usuario, id_cancha, id_horario, id_descuento, fecha_reserva, tarifa_base, valor_descuento, monto_final, estado, motivo_cancelacion, creado_en, actualizado_en, metodo_pago) values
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

insert into historial_reservas (id_historial, id_reserva, estado_anterior, estado_nuevo, detalle, registrado_en) values
(1, 1, NULL, 'PENDIENTE', 'Reserva creada con descuento aplicable a usuario', '2026-12-10 22:12:56'),
(2, 1, 'PENDIENTE', 'CONFIRMADA', 'Pago aprobado y comprobante generado', '2026-12-10 22:12:56'),
(3, 2, NULL, 'PENDIENTE', 'Reserva creada para usuario externo sin descuento', '2026-12-10 22:12:56');

insert into pagos (id_pago, id_reserva, monto, pasarela_pago, referencia_transaccion, estado_pago, fecha_pago, creado_en) values
(1, 1, 17500.00, 'Pasarela de Pagos', 'TXN-20261212-0001', 'APROBADO', '2026-12-10 10:15:00', '2026-12-10 22:12:56'),
(2, 2, 60000.00, 'Pasarela de Pagos', 'TXN-20261212-0002', 'PENDIENTE', NULL, '2026-12-10 22:12:56');

insert into comprobantes (id_comprobante, id_pago, codigo_comprobante, emitido_en) values
(1, 1, 'COMP-2026-000001', '2026-12-10 22:12:56');

-- Los próximos ids continúan después de los insertados.
select setval(pg_get_serial_sequence('usuarios', 'id_usuario'), (select max(id_usuario) from usuarios));
select setval(pg_get_serial_sequence('canchas', 'id_cancha'), (select max(id_cancha) from canchas));
select setval(pg_get_serial_sequence('horarios', 'id_horario'), (select max(id_horario) from horarios));
select setval(pg_get_serial_sequence('descuentos_usuarios', 'id_descuento'), (select max(id_descuento) from descuentos_usuarios));
select setval(pg_get_serial_sequence('reservas', 'id_reserva'), (select max(id_reserva) from reservas));
select setval(pg_get_serial_sequence('historial_reservas', 'id_historial'), (select max(id_historial) from historial_reservas));
select setval(pg_get_serial_sequence('pagos', 'id_pago'), (select max(id_pago) from pagos));
select setval(pg_get_serial_sequence('comprobantes', 'id_comprobante'), (select max(id_comprobante) from comprobantes));

commit;
