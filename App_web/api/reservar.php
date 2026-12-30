<?php
require_once __DIR__ . '/../config/api.php';

$datos = leer_json();
$id_usuario = exigir_sesion();
$id_reserva = crear_reserva(
    $conexion,
    $id_usuario,
    $_SESSION['tipo_usuario'],
    (int) ($datos['id_cancha'] ?? 0),
    (int) ($datos['id_horario'] ?? 0),
    trim((string) ($datos['fecha_reserva'] ?? '')),
    'la app móvil'
);
responder([
    'ok' => true,
    'mensaje' => 'Reserva realizada correctamente',
    'id_reserva' => $id_reserva,
]);
