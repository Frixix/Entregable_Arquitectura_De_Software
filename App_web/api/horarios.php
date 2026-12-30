<?php
// Horarios activos con el precio que pagaría quien inició sesión.
require_once __DIR__ . '/../config/api.php';

$descuentos = descuentos_vigentes($conexion);
$horarios = [];
foreach (consultar(
    $conexion,
    'SELECT h.id_horario, h.id_cancha, h.hora_inicio, h.hora_fin, h.activo, c.deporte, c.tarifa
     FROM horarios h JOIN canchas c ON c.id_cancha = h.id_cancha
     WHERE h.activo = 1
     ORDER BY h.id_cancha, h.hora_inicio'
) as $h) {
    $cotizacion = calcular_cotizacion(
        $h,
        $_SESSION['tipo_usuario'] ?? 'EXTERNO',
        $descuentos,
        horas_entre($h['hora_inicio'], $h['hora_fin'])
    );
    $horarios[] = [
        'id_horario' => (int) $h['id_horario'],
        'id_cancha' => (int) $h['id_cancha'],
        'hora_inicio' => $h['hora_inicio'],
        'hora_fin' => $h['hora_fin'],
        'activo' => (int) $h['activo'],
        'tarifa_base' => $cotizacion['tarifa_base'],
        'valor_descuento' => $cotizacion['valor_descuento'],
        'monto_final' => $cotizacion['monto_final'],
    ];
}
responder(['ok' => true, 'horarios' => $horarios]);
