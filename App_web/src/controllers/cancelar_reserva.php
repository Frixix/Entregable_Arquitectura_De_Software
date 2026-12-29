<?php
require_once '../../config/conexion.php';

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

$stmt = mysqli_prepare(
    $conexion,
    "UPDATE reservas SET estado = 'CANCELADA' WHERE id_reserva = ? AND id_usuario = ? AND estado = 'PENDIENTE'"
);
mysqli_stmt_bind_param($stmt, "ii", $id_reserva, $_SESSION['id_usuario']);
$ejecutado = mysqli_stmt_execute($stmt);
$filas_afectadas = mysqli_stmt_affected_rows($stmt);
mysqli_stmt_close($stmt);

if ($ejecutado && $filas_afectadas > 0) {
    $msg = urlencode("Reserva cancelada correctamente.");
    header("Location: ../views/mis_reservas.php?exito=$msg");
} else {
    $msg = urlencode("No se pudo cancelar la reserva (no existe, no te pertenece o ya no está PENDIENTE).");
    header("Location: ../views/mis_reservas.php?error=$msg");
}
exit;
?>