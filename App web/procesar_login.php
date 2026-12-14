<?php
include 'conexion.php';

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $correo = trim($_POST['correo']);
    $contraseña = $_POST['contraseña'];

    $stmt = mysqli_prepare($conexion, "SELECT id_usuario, nombre_completo, tipo_usuario, password_hash FROM usuarios WHERE correo = ? AND activo = 1");
    mysqli_stmt_bind_param($stmt, "s", $correo);
    mysqli_stmt_execute($stmt);
    $resultado = mysqli_stmt_get_result($stmt);

    if (mysqli_num_rows($resultado) == 1) {
        $fila = mysqli_fetch_assoc($resultado);
        
        // ⚠️ Nota: Los hash del dump son ejemplos. Cuando crees usuarios reales, usa password_hash()
        // Por ahora comparamos texto plano solo para pruebas — CAMBIAR en producción
        if ($contraseña === "admin123") {
            $_SESSION['id_usuario'] = $fila['id_usuario'];
            $_SESSION['nombre'] = $fila['nombre_completo'];
            $_SESSION['tipo_usuario'] = $fila['tipo_usuario'];
            
            if ($fila['tipo_usuario'] == 'ADMINISTRADOR') {
                header("Location: admin_panel.php");
            } else {
                header("Location: index.php");
            }
            exit;
        } else {
            header("Location: login.html?error=Contraseña incorrecta");
            exit;
        }
    } else {
        header("Location: login.html?error=El correo no está registrado o usuario inactivo");
        exit;
    }
} else {
    header("Location: login.html");
    exit;
}
?>