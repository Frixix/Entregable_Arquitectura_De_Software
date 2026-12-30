<?php
require_once __DIR__ . '/../../config/conexion.php';
require_once __DIR__ . '/../models/usuarios.php';

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    header("Location: ../views/registro.php");
    exit;
}

$nombre_completo = trim($_POST['nombre'] ?? '');
$correo = trim($_POST['correo'] ?? '');
$telefono = trim($_POST['telefono'] ?? '');
$telefono = ($telefono === '') ? null : $telefono;
$password = $_POST['contraseña'] ?? '';
$confirmar_password = $_POST['confirmar_contraseña'] ?? '';

// 1. Validar campos obligatorios y formato
if ($nombre_completo === '' || $correo === '' || $password === '') {
    $msg = urlencode("Por favor, completa todos los campos obligatorios.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

if (!filter_var($correo, FILTER_VALIDATE_EMAIL)) {
    $msg = urlencode("El correo electrónico no tiene un formato válido.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

if (strlen($password) < 6) {
    $msg = urlencode("La contraseña debe tener al menos 6 caracteres.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

if ($password !== $confirmar_password) {
    $msg = urlencode("Las contraseñas no coinciden.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

// 2. Verificar si el correo ya existe
$existe = correo_registrado($conexion, $correo);

if ($existe) {
    $msg = urlencode("Este correo ya está registrado.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

// 3. Crear la cuenta (contraseña con hash y código único)
try {
    registrar_usuario($conexion, $nombre_completo, $correo, $telefono, $password);
    $msg = urlencode("Cuenta creada. Ya puedes iniciar sesión.");
    header("Location: ../views/registro.php?exito=$msg");
} catch (PDOException $e) {
    error_log("Error al registrar usuario: " . $e->getMessage());
    $msg = urlencode("Ocurrió un error al registrar el usuario. Intenta nuevamente.");
    header("Location: ../views/registro.php?error=$msg");
}
exit;
?>