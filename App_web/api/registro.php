<?php
header('Content-Type: application/json; charset=utf-8');
require_once '../config/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'mensaje' => 'Método no permitido']);
    exit;
}

$input = json_decode(file_get_contents('php://input'), true) ?? $_POST;
$nombre = trim($input['nombre_completo'] ?? ($input['nombre'] ?? ''));
$correo = trim($input['correo'] ?? '');
$telefono = trim($input['telefono'] ?? '');
$contrasena = $input['contrasena'] ?? '';
$tipo_usuario = 'USUARIO';

if ($nombre === '' || $correo === '' || $contrasena === '') {
    http_response_code(400);
    echo json_encode(['ok' => false, 'mensaje' => 'Todos los campos son obligatorios']);
    exit;
}

$stmt_chk = mysqli_prepare($conexion, "SELECT id_usuario FROM usuarios WHERE correo = ? LIMIT 1");
mysqli_stmt_bind_param($stmt_chk, "s", $correo);
mysqli_stmt_execute($stmt_chk);
mysqli_stmt_store_result($stmt_chk);
if (mysqli_stmt_num_rows($stmt_chk) > 0) {
    mysqli_stmt_close($stmt_chk);
    http_response_code(409);
    echo json_encode(['ok' => false, 'mensaje' => 'El correo ya está registrado']);
    exit;
}
mysqli_stmt_close($stmt_chk);

$codigo_usuario = 'USR-' . date('Ymd') . '-' . rand(1000, 9999);
$hash = password_hash($contrasena, PASSWORD_DEFAULT);
$tel_param = $telefono !== '' ? $telefono : null;

$stmt = mysqli_prepare(
    $conexion,
    "INSERT INTO usuarios (tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo)
     VALUES (?, ?, ?, ?, ?, ?, 1)"
);
mysqli_stmt_bind_param($stmt, "ssssss", $tipo_usuario, $codigo_usuario, $nombre, $correo, $tel_param, $hash);

if (mysqli_stmt_execute($stmt)) {
    $id_nuevo = mysqli_insert_id($conexion);
    echo json_encode([
        'ok' => true,
        'mensaje' => 'Usuario registrado correctamente',
        'id_usuario' => $id_nuevo
    ]);
} else {
    http_response_code(500);
    echo json_encode(['ok' => false, 'mensaje' => 'Error al registrar usuario']);
}
mysqli_stmt_close($stmt);