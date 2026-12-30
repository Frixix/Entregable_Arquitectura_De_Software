<?php
require_once __DIR__ . '/../config/api.php';

$datos = leer_json();
$correo = trim((string) ($datos['correo'] ?? ''));
$contrasena = (string) ($datos['contrasena'] ?? '');
if ($correo === '' || $contrasena === '') {
    fallar('Correo y contraseña requeridos');
}

$usuario = validar_credenciales($conexion, $correo, $contrasena);
if (!$usuario) {
    fallar('Credenciales incorrectas', 401);
}
abrir_sesion_de($usuario);
responder(['ok' => true, 'sesion' => session_id(), 'usuario' => $usuario]);
