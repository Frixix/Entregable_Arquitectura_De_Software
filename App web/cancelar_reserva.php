<?php
include 'conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}

$id_reserva = $_GET['id_reserva'];

$stmt = mysqli_prepare($conexion, "UPDATE reservas SET estado = 'CANCELADA' WHERE id_reserva = ? AND id_usuario = ? AND estado = 'PENDIENTE'");
mysqli_stmt_bind_param($stmt, "ii", $id_reserva, $_SESSION['id_usuario']);

if (mysqli_stmt_execute($stmt)) {
    header("Location: mis_reservas.php?exito=Reserva cancelada correctamente");
} else {
    header("Location: mis_reservas.php?error=No se pudo cancelar la reserva");
}
exit;
?>
