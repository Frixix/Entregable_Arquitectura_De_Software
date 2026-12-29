<?php
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: GET");
header("Access-Control-Allow-Headers: Content-Type");

$id_usuario = isset($_GET["id_usuario"]) ? intval($_GET["id_usuario"]) : 0;

if ($id_usuario <= 0) {
    http_response_code(400);
    echo json_encode(["ok" => false, "mensaje" => "id_usuario inválido", "reservas" => []]);
    exit;
}

try {
    $pdo = new PDO(
        "mysql:host=localhost;dbname=sircd;charset=utf8mb4",
        "root",
        "",
        [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]
    );

    $sql = "SELECT
                r.id_reserva,
                r.id_usuario,
                r.id_cancha,
                r.id_horario,
                c.nombre AS nombre_cancha,
                r.fecha_reserva,
                h.hora_inicio,
                h.hora_fin,
                r.tarifa_base,
                r.valor_descuento,
                r.monto_final,
                r.estado,
                COALESCE(r.metodo_pago, '') AS metodo_pago,
                COALESCE(p.estado_pago, 'PENDIENTE') AS estado_pago,
                COALESCE(comp.codigo_comprobante, '') AS numero_factura
            FROM reservas r
            LEFT JOIN canchas c ON c.id_cancha = r.id_cancha
            LEFT JOIN horarios h ON h.id_horario = r.id_horario
            LEFT JOIN pagos p ON p.id_pago = (
                SELECT p2.id_pago
                FROM pagos p2
                WHERE p2.id_reserva = r.id_reserva
                ORDER BY p2.id_pago DESC
                LIMIT 1
            )
            LEFT JOIN comprobantes comp ON comp.id_pago = p.id_pago
            WHERE r.id_usuario = ?
            ORDER BY r.id_reserva DESC";

    $stmt = $pdo->prepare($sql);
    $stmt->execute([$id_usuario]);
    $reservas = $stmt->fetchAll(PDO::FETCH_ASSOC);

    echo json_encode([
        "ok" => true,
        "reservas" => $reservas
    ]);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode([
        "ok" => false,
        "mensaje" => "Error: " . $e->getMessage(),
        "reservas" => []
    ]);
}