<?php
require_once __DIR__ . '/../config/api.php';

$datos = leer_json();
$id_usuario = exigir_sesion();
$pago = registrar_pago(
    $conexion,
    (int) ($datos['id_reserva'] ?? 0),
    $id_usuario,
    trim((string) ($datos['metodo_pago'] ?? '')),
    trim((string) ($datos['estado_pago'] ?? '')),
    'app móvil'
);
responder(['ok' => true, 'mensaje' => 'Pago registrado correctamente'] + $pago);
