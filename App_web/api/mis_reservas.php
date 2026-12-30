<?php
require_once __DIR__ . '/../config/api.php';

$reservas = consultar(
    $conexion,
    "SELECT r.id_reserva, r.id_usuario, r.id_cancha, r.id_horario, c.nombre AS nombre_cancha,
            r.fecha_reserva, h.hora_inicio, h.hora_fin, r.tarifa_base, r.valor_descuento, r.monto_final,
            r.estado, COALESCE(r.metodo_pago, '') AS metodo_pago,
            p.estado_pago, COALESCE(comp.codigo_comprobante, '') AS numero_factura
     FROM reservas r
     LEFT JOIN canchas c ON c.id_cancha = r.id_cancha
     LEFT JOIN horarios h ON h.id_horario = r.id_horario
     LEFT JOIN pagos p ON p.id_pago = (SELECT MAX(p2.id_pago) FROM pagos p2 WHERE p2.id_reserva = r.id_reserva)
     LEFT JOIN comprobantes comp ON comp.id_pago = p.id_pago
     WHERE r.id_usuario = ?
     ORDER BY r.id_reserva DESC",
    [exigir_sesion()]
)->fetchAll();

foreach ($reservas as &$r) {
    $r['estado_pago'] ??= 'PENDIENTE';
}
responder(['ok' => true, 'reservas' => $reservas]);
