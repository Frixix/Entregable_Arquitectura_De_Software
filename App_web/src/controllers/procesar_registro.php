<?php
require_once '../../config/conexion.php';

if ($_SERVER["REQUEST_METHOD"] !== "POST") {
    header("Location: ../views/registro.php");
    exit;
}

$nombre_completo = trim($_POST['nombre_completo'] ?? '');
$correo = trim($_POST['correo'] ?? '');
$telefono = trim($_POST['telefono'] ?? '');
$telefono = ($telefono === '') ? null : $telefono;
$password = $_POST['contraseña'] ?? '';
$confirmar_password = $_POST['confirmar_contraseña'] ?? '';

// 1. Validar campos obligatorios y formato
if ($nombre_completo === '' || $correo === '' || $password === '') {
    $msg = urlencode("Por favor, completa todos los campos obligatorios.");
    header("Location: ../views/registro.html?error=$msg");
    exit;
}

if (!filter_var($correo, FILTER_VALIDATE_EMAIL)) {
    $msg = urlencode("El correo electrónico no tiene un formato válido.");
    header("Location: ../views/registro.html?error=$msg");
    exit;
}

if (strlen($password) < 6) {
    $msg = urlencode("La contraseña debe tener al menos 6 caracteres.");
    header("Location: ../views/registro.html?error=$msg");
    exit;
}

if ($password !== $confirmar_password) {
    $msg = urlencode("Las contraseñas no coinciden.");
    header("Location: ../views/registro.html?error=$msg");
    exit;
}

// 2. Verificar si el correo ya existe
$stmt_check = mysqli_prepare($conexion, "SELECT id_usuario FROM usuarios WHERE correo = ? LIMIT 1");
mysqli_stmt_bind_param($stmt_check, "s", $correo);
mysqli_stmt_execute($stmt_check);
mysqli_stmt_store_result($stmt_check);
$existe = mysqli_stmt_num_rows($stmt_check) > 0;
mysqli_stmt_close($stmt_check);

if ($existe) {
    $msg = urlencode("Este correo ya está registrado.");
    header("Location: ../views/registro.php?error=$msg");
    exit;
}

// 3. Generar hash seguro y código único más robusto
$password_hash = password_hash($password, PASSWORD_DEFAULT);
$codigo_usuario = 'USR-' . date('Ymd') . '-' . strtoupper(bin2hex(random_bytes(3)));
$tipo_usuario = 'USUARIO';

// 4. Insertar nuevo usuario
$stmt_ins = mysqli_prepare(
    $conexion,
    "INSERT INTO usuarios (tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo)
     VALUES (?, ?, ?, ?, ?, ?, 1)"
);
mysqli_stmt_bind_param($stmt_ins, "ssssss", $tipo_usuario, $codigo_usuario, $nombre_completo, $correo, $telefono, $password_hash);

try {
    mysqli_stmt_execute($stmt_ins);
    mysqli_stmt_close($stmt_ins);
    header("Location: ../views/registro.php?exito=1");
} catch (mysqli_sql_exception $e) {
    error_log("Error al registrar usuario ($correo): " . $e->getMessage());
    mysqli_stmt_close($stmt_ins);
    $msg = urlencode("Ocurrió un error al registrar el usuario. Intenta nuevamente.");
    header("Location: ../views/registro.php?error=$msg");
}
exit;
?>