<?php
require_once '../../config/conexion.php';

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    header("Location: ../views/login.php");
    exit;
}

$correo = trim($_POST['correo'] ?? '');
$password = $_POST['contraseña'] ?? '';

if ($correo === '' || $password === '') {
    $msg = urlencode("Por favor, completa todos los campos.");
    header("Location: ../views/login.html?error=$msg");
    exit;
}

$stmt = mysqli_prepare(
    $conexion,
    "SELECT id_usuario, nombre_completo, tipo_usuario, password_hash
     FROM usuarios
     WHERE correo = ? AND activo = 1
     LIMIT 1"
);
mysqli_stmt_bind_param($stmt, "s", $correo);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);
$fila = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt);

// Verificar la contraseña contra el hash almacenado en la base de datos
if ($fila && password_verify($password, $fila['password_hash'])) {
    // Prevenir fijación de sesión
    session_regenerate_id(true);

    $_SESSION['id_usuario'] = $fila['id_usuario'];
    $_SESSION['nombre'] = $fila['nombre_completo'];
    $_SESSION['tipo_usuario'] = $fila['tipo_usuario'];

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