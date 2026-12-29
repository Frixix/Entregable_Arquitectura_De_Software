<?php
header('Content-Type: application/json; charset=utf-8');
require_once '../config/conexion.php';

$fecha = trim($_GET['fecha'] ?? date('Y-m-d'));
$dt = DateTime::createFromFormat('Y-m-d', $fecha);
if (!$dt || $dt->format('Y-m-d') !== $fecha) {
    http_response_code(400);
    echo json_encode(['ok' => false, 'mensaje' => 'Formato de fecha no válido (usa YYYY-MM-DD)']);
    exit;
}

$sql = "SELECT c.id_cancha, c.nombre, c.deporte, c.tarifa,
               h.id_horario, h.hora_inicio, h.hora_fin,
               CASE WHEN r.id_reserva IS NULL THEN 1 ELSE 0 END AS disponible
        FROM canchas c
        JOIN horarios h ON c.id_cancha = h.id_cancha
        LEFT JOIN reservas r
               ON r.id_cancha = c.id_cancha
              AND r.id_horario = h.id_horario
              AND r.fecha_reserva = ?
              AND r.estado NOT IN ('CANCELADA')
        WHERE c.estado = 'DISPONIBLE' AND h.activo = 1
        ORDER BY c.nombre, h.hora_inicio";

$stmt = mysqli_prepare($conexion, $sql);
mysqli_stmt_bind_param($stmt, "s", $fecha);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);

$horarios = [];
while ($fila = mysqli_fetch_assoc($resultado)) {
    $fila['id_cancha'] = (int) $fila['id_cancha'];
    $fila['id_horario'] = (int) $fila['id_horario'];
    $fila['tarifa'] = (float) $fila['tarifa'];
    $fila['disponible'] = (bool) $fila['disponible'];
    $horarios[] = $fila;
}
mysqli_stmt_close($stmt);

echo json_encode([
    'ok' => true,
    'fecha' => $fecha,
    'horarios' => $horarios
]);