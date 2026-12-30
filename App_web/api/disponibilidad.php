<?php
require_once __DIR__ . '/../config/api.php';

$fecha = trim($_GET['fecha'] ?? date('Y-m-d'));
$dt = DateTime::createFromFormat('Y-m-d', $fecha);
if (!$dt || $dt->format('Y-m-d') !== $fecha) {
    fallar('Formato de fecha no válido (usa YYYY-MM-DD)');
}

$horarios = [];
foreach (consultar(
    $conexion,
    "SELECT c.id_cancha, c.nombre, c.deporte, c.tarifa, h.id_horario, h.hora_inicio, h.hora_fin,
            CASE WHEN EXISTS (
                SELECT 1 FROM reservas r
                WHERE r.id_cancha = c.id_cancha AND r.id_horario = h.id_horario
                  AND r.fecha_reserva = ? AND r.estado <> 'CANCELADA'
            ) THEN 0 ELSE 1 END AS disponible
     FROM canchas c
     JOIN horarios h ON c.id_cancha = h.id_cancha
     WHERE c.estado = 'DISPONIBLE' AND h.activo = 1
     ORDER BY c.nombre, h.hora_inicio",
    [$fecha]
) as $h) {
    $h['id_cancha'] = (int) $h['id_cancha'];
    $h['id_horario'] = (int) $h['id_horario'];
    $h['tarifa'] = (float) $h['tarifa'];
    $h['disponible'] = (bool) $h['disponible'] && !horario_ya_empezo($fecha, $h['hora_inicio']);
    $horarios[] = $h;
}
responder(['ok' => true, 'fecha' => $fecha, 'horarios' => $horarios]);
