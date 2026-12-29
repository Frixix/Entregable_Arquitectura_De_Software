<?php
header("Content-Type: application/json; charset=UTF-8");
header("Access-Control-Allow-Origin: *");
header("Access-Control-Allow-Methods: POST");
header("Access-Control-Allow-Headers: Content-Type");

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(["ok" => false, "mensaje" => "Método no permitido"]);
    exit;
}

$data = json_decode(file_get_contents("php://input"), true);
$id_reserva  = isset($data["id_reserva"]) ? intval($data["id_reserva"]) : 0;
$metodo_pago = isset($data["metodo_pago"]) ? trim($data["metodo_pago"]) : "";
$estado_pago = isset($data["estado_pago"]) ? trim($data["estado_pago"]) : "";

$metodos = ["TARJETA", "TRANSFERENCIA", "EFECTIVO"];
$estados = ["PENDIENTE", "APROBADO", "RECHAZADO", "REEMBOLSADO"];

if ($id_reserva <= 0 || !in_array($metodo_pago, $metodos, true) || !in_array($estado_pago, $estados, true)) {
    http_response_code(400);
    echo json_encode(["ok" => false, "mensaje" => "Datos de pago inválidos"]);
    exit;
}

try {
    $pdo = new PDO(
        "mysql:host=localhost;dbname=sircd;charset=utf8mb4",
        "root",
        "",
        [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]
    );

    $pdo->beginTransaction();

    // 1. Obtener datos actuales de la reserva
    $stmtRes = $pdo->prepare("SELECT monto_final, estado FROM reservas WHERE id_reserva = ?");
    $stmtRes->execute([$id_reserva]);
    $reserva = $stmtRes->fetch(PDO::FETCH_ASSOC);

    if (!$reserva) {
        $pdo->rollBack();
        http_response_code(404);
        echo json_encode(["ok" => false, "mensaje" => "Reserva no encontrada"]);
        exit;
    }

    if ($reserva["estado"] === "CANCELADA") {
        $pdo->rollBack();
        http_response_code(400);
        echo json_encode(["ok" => false, "mensaje" => "No se puede pagar una reserva cancelada"]);
        exit;
    }

    $estado_anterior = $reserva["estado"];
    $nuevo_estado = $estado_pago === "APROBADO" ? "CONFIRMADA" : $estado_anterior;
    $monto = floatval($reserva["monto_final"]);

    // 2. Actualizar la tabla reservas (metodo_pago y estado)
    $stmtUpd = $pdo->prepare(
        "UPDATE reservas SET metodo_pago = ?, estado = ? WHERE id_reserva = ?"
    );
    $stmtUpd->execute([$metodo_pago, $nuevo_estado, $id_reserva]);

    // 3. Registrar el pago en la tabla pagos
    $referencia = "TXN-" . date("YmdHis") . "-" . str_pad((string)$id_reserva, 4, "0", STR_PAD_LEFT);
    $fecha_pago = $estado_pago === "APROBADO" ? date("Y-m-d H:i:s") : null;

    $stmtPago = $pdo->prepare(
        "INSERT INTO pagos (id_reserva, monto, pasarela_pago, referencia_transaccion, estado_pago, fecha_pago)
         VALUES (?, ?, ?, ?, ?, ?)"
    );
    $stmtPago->execute([
        $id_reserva,
        $monto,
        $metodo_pago,
        $referencia,
        $estado_pago,
        $fecha_pago
    ]);
    $id_pago = (int)$pdo->lastInsertId();

    // 4. Generar comprobante en la tabla comprobantes si fue APROBADO
    $codigo_comprobante = "";
    if ($estado_pago === "APROBADO") {
        $codigo_comprobante = "COMP-" . date("Y") . "-" . str_pad((string)$id_pago, 6, "0", STR_PAD_LEFT);
        $stmtComp = $pdo->prepare(
            "INSERT INTO comprobantes (id_pago, codigo_comprobante) VALUES (?, ?)"
        );
        $stmtComp->execute([$id_pago, $codigo_comprobante]);
    }

    // 5. Registrar en historial_reservas
    $stmtHist = $pdo->prepare(
        "INSERT INTO historial_reservas (id_reserva, estado_anterior, estado_nuevo, detalle)
         VALUES (?, ?, ?, ?)"
    );
    $detalle = $estado_pago === "APROBADO"
        ? "Pago aprobado ($metodo_pago) y comprobante generado"
        : "Registro de pago en estado $estado_pago ($metodo_pago)";
    $stmtHist->execute([$id_reserva, $estado_anterior, $nuevo_estado, $detalle]);

    $pdo->commit();

    echo json_encode([
        "ok" => true,
        "id_pago" => $id_pago,
        "numero_factura" => $codigo_comprobante,
        "estado" => $nuevo_estado,
        "estado_pago" => $estado_pago,
        "metodo_pago" => $metodo_pago,
        "referencia_transaccion" => $referencia,
        "mensaje" => "Pago registrado correctamente"
    ]);
} catch (Throwable $e) {
    if (isset($pdo) && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    http_response_code(500);
    echo json_encode(["ok" => false, "mensaje" => "Error: " . $e->getMessage()]);
}