<?php
require_once __DIR__ . '/../config/api.php';

$descuentos = descuentos_vigentes($conexion);
$canchas = [];
foreach (consultar(
    $conexion,
    'SELECT id_cancha, nombre, deporte, tarifa, estado, restricciones FROM canchas ORDER BY nombre'
) as $c) {
    $c['id_cancha'] = (int) $c['id_cancha'];
    $c['tarifa'] = (float) $c['tarifa'];
    $c['tarifa_institucional'] = calcular_cotizacion($c, 'USUARIO', $descuentos)['monto_final'];
    $canchas[] = $c;
}
responder(['ok' => true, 'canchas' => $canchas]);
