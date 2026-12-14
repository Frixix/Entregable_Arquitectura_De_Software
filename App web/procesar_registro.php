<?php
include 'conexion.php';

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $nombre_completo = trim($_POST['nombre_completo']);
    $correo = trim($_POST['correo']);
    $telefono = trim($_POST['telefono'] ?? null);
    $contraseña = $_POST['contraseña'];
    $confirmar_contraseña = $_POST['confirmar_contraseña'];

    // Validar que las contraseñas coincidan
    if ($contraseña !== $confirmar_contraseña) {
        header("Location: registro.html?error=Las contraseñas no coinciden");
        exit;
    }

    // Verificar si el correo ya existe
    $stmt = mysqli_prepare($conexion, "SELECT id_usuario FROM usuarios WHERE correo = ?");
    mysqli_stmt_bind_param($stmt, "s", $correo);
    mysqli_stmt_execute($stmt);
    mysqli_stmt_store_result($stmt);
    
    if (mysqli_stmt_num_rows($stmt) > 0) {
        header("Location: registro.html?error=Este correo ya está registrado");
        exit;
    }
    mysqli_stmt_close($stmt);

    // Generar hash seguro de la contraseña
    $password_hash = password_hash($contraseña, PASSWORD_DEFAULT);
    
    // Generar código de usuario automático
    $codigo_usuario = 'USR-' . date('Ymd') . '-' . rand(1000, 9999);
    $tipo_usuario = 'USUARIO';

    // Insertar nuevo usuario
    $stmt = mysqli_prepare($conexion, "INSERT INTO usuarios (tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo) VALUES (?, ?, ?, ?, ?, ?, 1)");
    mysqli_stmt_bind_param($stmt, "ssssss", $tipo_usuario, $codigo_usuario, $nombre_completo, $correo, $telefono, $password_hash);

    if (mysqli_stmt_execute($stmt)) {
        header("Location: registro.html?exito=1");
    } else {
        header("Location: registro.html?error=Error al registrar: " . mysqli_error($conexion));
    }
    
    mysqli_stmt_close($stmt);
    mysqli_close($conexion);
} else {
    header("Location: registro.html");
    exit;
}
?>
