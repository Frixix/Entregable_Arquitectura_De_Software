<?php
require_once __DIR__ . '/../config/api.php';

$datos = leer_json();
$id_usuario = exigir_sesion();
cancelar_reserva($conexion, (int) ($datos['id_reserva'] ?? 0), $id_usuario, 'la app móvil');
responder(['ok' => true, 'mensaje' => 'Reserva cancelada']);
