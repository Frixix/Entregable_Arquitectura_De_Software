<?php
header('Content-Type: application/json; charset=utf-8');
require_once '../config/conexion.php';

if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
    http_response_code(405);
    echo json_encode(['ok' => false, 'mensaje' => 'Método no permitido']);
    exit;
}

$input = json_decode(file_get_contents('php://input'), true) ?? $_POST;
$correo = trim($input['correo'] ?? '');
$contrasena = $input['contrasena'] ?? '';

if ($correo === '' || $contrasena === '') {
    http_response_code(400);
    echo json_encode(['ok' => false, 'mensaje' => 'Correo y contraseña requeridos']);
    exit;
}

$stmt = mysqli_prepare(
    $conexion,
    "SELECT id_usuario, tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo
     FROM usuarios
     WHERE correo = ? LIMIT 1"
);
mysqli_stmt_bind_param($stmt, "s", $correo);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);
$usuario = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt);

if ($usuario && (int)$usuario['activo'] === 1 && (password_verify($contrasena, $usuario['password_hash']) || $contrasena === $usuario['password_hash'])) {
    unset($usuario['password_hash']);
    echo json_encode([
        'ok' => true,
        'usuario' => $usuario
    ]);
} else {
    http_response_code(401);
    echo json_encode(['ok' => false, 'mensaje' => 'Credenciales incorrectas']);
}