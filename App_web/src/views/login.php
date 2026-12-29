<?php
if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

// Si el usuario ya inició sesión, redirigirlo según su rol
if (isset($_SESSION['id_usuario'])) {
    if (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR') {
        header("Location: admin_panel.php");
    } else {
        header("Location: ../../public/index.php");
    }
    exit;
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Iniciar Sesión - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
</head>
<body class="fondo-login">
    <div class="contenedor-login">
        <h1>🏟️ SIRCD</h1>
        <p class="subtitulo">Sistema de Reserva de Canchas Deportivas</p>
        <h2>Iniciar Sesión</h2>

        <?php if (isset($_GET['error'])): ?>
            <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
        <?php endif; ?>

        <form action="../controllers/procesar_login.php" method="POST">
            <div class="campo">
                <label for="correo">Correo electrónico:</label>
                <input type="email" id="correo" name="correo" required>
            </div>
            <div class="campo">
                <label for="contraseña">Contraseña:</label>
                <input type="password" id="contraseña" name="contraseña" required>
            </div>
            <button type="submit" class="btn-principal">Ingresar</button>
        </form>
        <p class="enlace">¿No tienes cuenta? <a href="registro.php">Registrarse aquí</a></p>
    </div>
</body>
</html>