<?php
require_once __DIR__ . '/../../config/conexion.php';
require_once __DIR__ . '/../models/reservas.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../views/login.php");
    exit;
}

// Validar que el ID exista y sea un entero positivo
$id_reserva = filter_input(INPUT_GET, 'id_reserva', FILTER_VALIDATE_INT);

if (!$id_reserva || $id_reserva <= 0) {
    $msg = urlencode("ID de reserva no válido.");
    header("Location: ../views/mis_reservas.php?error=$msg");
    exit;
}

try {
    cancelar_reserva($conexion, $id_reserva, (int) $_SESSION['id_usuario'], 'la web');
    $msg = urlencode("Reserva cancelada correctamente.");
    header("Location: ../views/mis_reservas.php?exito=$msg");
} catch (ErrorReserva $e) {
    header("Location: ../views/mis_reservas.php?error=" . urlencode($e->getMessage()));
}
exit;
?>