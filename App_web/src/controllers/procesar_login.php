<?php
require_once __DIR__ . '/../../config/conexion.php';
require_once __DIR__ . '/../models/usuarios.php';

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    header("Location: ../views/login.php");
    exit;
}

$correo = trim($_POST['correo'] ?? '');
$password = $_POST['contraseña'] ?? '';

if ($correo === '' || $password === '') {
    $msg = urlencode("Por favor, completa todos los campos.");
    header("Location: ../views/login.php?error=$msg");
    exit;
}

$fila = validar_credenciales($conexion, $correo, $password);

if ($fila) {
    abrir_sesion_de($fila);

    if ($fila['tipo_usuario'] === 'ADMINISTRADOR') {
        header("Location: ../views/admin_panel.php");
    } else {
        header("Location: ../../public/index.php");
    }
    exit;
}

// Mensaje genérico para evitar enumeración de usuarios
$msg = urlencode("Correo o contraseña incorrectos.");
header("Location: ../views/login.php?error=$msg");
exit;
?>