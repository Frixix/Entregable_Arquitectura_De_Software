<?php
$servidor = "localhost";
$usuario = "root";
$contraseña = "";  // En XAMPP, el usuario root NO tiene contraseña por defecto
$base = "sircd";

$conexion = mysqli_connect($servidor, $usuario, $contraseña, $base);

if (!$conexion) {
    die("❌ Error de conexión: " . mysqli_connect_error());
}

mysqli_set_charset($conexion, "utf8mb4");
session_start();
?>
