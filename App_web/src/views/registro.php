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
    <title>Registro - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
</head>
<body class="fondo-login">
    <div class="contenedor-login">
        <h1>🏟️ SIRCD</h1>
        <p class="subtitulo">Sistema de Reserva de Canchas Deportivas</p>
        <h2>Crear Cuenta</h2>

        <?php if (isset($_GET['error'])): ?>
            <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
        <?php endif; ?>
        <?php if (isset($_GET['exito'])): ?>
            <div class="alerta exito">¡Registro exitoso! Ya puedes <a href="login.php">iniciar sesión</a>.</div>
        <?php endif; ?>

        <form action="../controllers/procesar_registro.php" method="POST">
            <div class="campo">
                <label for="nombre_completo">Nombre completo:</label>
                <input type="text" id="nombre_completo" name="nombre_completo" required>
            </div>
            <div class="campo">
                <label for="correo">Correo electrónico:</label>
                <input type="email" id="correo" name="correo" required>
            </div>
            <div class="campo">
                <label for="telefono">Teléfono:</label>
                <input type="tel" id="telefono" name="telefono">
            </div>
            <div class="campo">
                <label for="contraseña">Contraseña:</label>
                <input type="password" id="contraseña" name="contraseña" minlength="6" required>
            </div>
            <div class="campo">
                <label for="confirmar_contraseña">Confirmar contraseña:</label>
                <input type="password" id="confirmar_contraseña" name="confirmar_contraseña" minlength="6" required>
            </div>
            <button type="submit" class="btn-principal">Registrarse</button>
        </form>
        <p class="enlace">¿Ya tienes cuenta? <a href="login.php">Iniciar sesión aquí</a></p>
    </div>
</body>
</html>