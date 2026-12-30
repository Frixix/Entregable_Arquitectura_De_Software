<?php
require_once __DIR__ . '/../config/api.php';

$datos = leer_json();
$nombre = trim((string) ($datos['nombre_completo'] ?? ''));
$correo = trim((string) ($datos['correo'] ?? ''));
$telefono = trim((string) ($datos['telefono'] ?? ''));
$contrasena = (string) ($datos['contrasena'] ?? '');

if ($nombre === '' || !filter_var($correo, FILTER_VALIDATE_EMAIL) || strlen($contrasena) < 6) {
    fallar('Escribe tu nombre, un correo válido y una contraseña de mínimo 6 caracteres');
}
if (correo_registrado($conexion, $correo)) {
    fallar('El correo ya está registrado', 409);
}

$usuario = registrar_usuario($conexion, $nombre, $correo, $telefono, $contrasena);
abrir_sesion_de($usuario);
responder([
    'ok' => true,
    'mensaje' => 'Usuario registrado correctamente',
    'id_usuario' => $usuario['id_usuario'],
    'sesion' => session_id(),
    'usuario' => $usuario,
]);
