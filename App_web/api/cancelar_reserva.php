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
$id_reserva = isset($data["id_reserva"]) ? intval($data["id_reserva"]) : 0;

if ($id_reserva <= 0) {
    http_response_code(400);
    echo json_encode(["ok" => false, "mensaje" => "id_reserva inválido"]);
    exit;
}

try {
    $pdo = new PDO(
        "mysql:host=localhost;dbname=sircd;charset=utf8mb4",
        "root",
        "",
        [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]
    );

    $stmt = $pdo->prepare(
        "UPDATE reservas SET estado = 'CANCELADA' WHERE id_reserva = ? AND estado <> 'COMPLETADA'"
    );
    $stmt->execute([$id_reserva]);
    $filas = $stmt->rowCount();

    echo json_encode([
        "ok" => true,
        "filas_afectadas" => $filas,
        "mensaje" => $filas > 0 ? "Reserva cancelada" : "La reserva ya estaba cancelada o no existe"
    ]);
} catch (Throwable $e) {
    http_response_code(500);
    echo json_encode(["ok" => false, "mensaje" => "Error: " . $e->getMessage()]);
}