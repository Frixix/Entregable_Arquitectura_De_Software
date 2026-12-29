<?php
header('Content-Type: application/json; charset=utf-8');
require_once '../config/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'mensaje' => 'Método no permitido']);
    exit;
}

$input = json_decode(file_get_contents('php://input'), true) ?? $_POST;
$id_usuario = (int) ($input['id_usuario'] ?? 0);
$id_cancha = (int) ($input['id_cancha'] ?? 0);
$id_horario = (int) ($input['id_horario'] ?? 0);
$fecha_reserva = trim($input['fecha_reserva'] ?? '');

$dt = DateTime::createFromFormat('Y-m-d', $fecha_reserva);
if ($id_usuario <= 0 || $id_cancha <= 0 || $id_horario <= 0 || !$dt || $dt->format('Y-m-d') !== $fecha_reserva) {
    http_response_code(400);
    echo json_encode(['ok' => false, 'mensaje' => 'Datos de reserva no válidos']);
    exit;
}

$estado = 'PENDIENTE';
mysqli_begin_transaction($conexion);

try {
    $stmt_verif = mysqli_prepare(
        $conexion,
        "SELECT id_reserva FROM reservas
         WHERE id_cancha = ? AND id_horario = ? AND fecha_reserva = ? AND estado NOT IN ('CANCELADA')
         LIMIT 1 FOR UPDATE"
    );
    mysqli_stmt_bind_param($stmt_verif, "iis", $id_cancha, $id_horario, $fecha_reserva);
    mysqli_stmt_execute($stmt_verif);
    mysqli_stmt_store_result($stmt_verif);
    $ocupada = mysqli_stmt_num_rows($stmt_verif) > 0;
    mysqli_stmt_close($stmt_verif);

    if ($ocupada) {
        mysqli_rollback($conexion);
        http_response_code(409);
        echo json_encode(['ok' => false, 'mensaje' => 'Esta cancha ya fue reservada en ese horario']);
        exit;
    }

    $stmt_ins = mysqli_prepare(
        $conexion,
        "INSERT INTO reservas (id_usuario, id_cancha, id_horario, fecha_reserva, estado)
         VALUES (?, ?, ?, ?, ?)"
    );
    mysqli_stmt_bind_param($stmt_ins, "iiiss", $id_usuario, $id_cancha, $id_horario, $fecha_reserva, $estado);
    mysqli_stmt_execute($stmt_ins);
    $id_reserva = mysqli_insert_id($conexion);
    mysqli_stmt_close($stmt_ins);

    mysqli_commit($conexion);
    echo json_encode([
        'ok' => true,
        'mensaje' => 'Reserva realizada correctamente',
        'id_reserva' => $id_reserva
    ]);
} catch (mysqli_sql_exception $ex) {
    mysqli_rollback($conexion);
    http_response_code(500);
    echo json_encode(['ok' => false, 'mensaje' => 'Error al crear la reserva']);
}