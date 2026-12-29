<?php
header('Content-Type: application/json; charset=utf-8');
require_once '../config/conexion.php';

$resultado = mysqli_query(
    $conexion,
    "SELECT id_cancha, nombre, deporte, tarifa, estado FROM canchas ORDER BY nombre"
);

$canchas = [];
if ($resultado) {
    while ($fila = mysqli_fetch_assoc($resultado)) {
        $fila['id_cancha'] = (int) $fila['id_cancha'];
        $fila['tarifa'] = (float) $fila['tarifa'];
        $canchas[] = $fila;
    }
}

echo json_encode([
    'ok' => true,
    'canchas' => $canchas
]);