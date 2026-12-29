<?php
if (session_status() === PHP_SESSION_NONE) {
    session_start();
}
if (isset($_SESSION['id_usuario'])) {
    header("Location: " . (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR' ? "admin_panel.php" : "../../public/index.php"));
    exit;
}
$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Crear Cuenta</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=4">
</head>
<body>
    <div class="login-split">
        <section class="login-hero">
            <div class="login-logo-box">⚽</div>
            <h1>Reserva de<br>Canchas</h1>
            <p class="subtitulo-hero">Sistema de escenarios deportivos · CUN</p>
            <ul class="login-beneficios">
                <li><span class="check-circle">✓</span> Consulta la disponibilidad en tiempo real</li>
                <li><span class="check-circle">✓</span> Agenda tu cancha en segundos</li>
                <li><span class="check-circle">✓</span> Tarifas preferenciales para la comunidad</li>
            </ul>
        </section>

        <section class="login-panel">
            <div class="login-card">
                <h2>Crear Cuenta</h2>
                <p class="subtitulo-form">Regístrate para reservar escenarios deportivos</p>

                <?php if (isset($_GET['error'])): ?>
                    <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
                <?php endif; ?>
                <?php if (isset($_GET['exito'])): ?>
                    <div class="alerta exito"><?php echo $e($_GET['exito']); ?></div>
                <?php endif; ?>

                <form action="../controllers/procesar_registro.php" method="POST">
                    <div class="campo">
                        <label for="nombre">Nombre completo</label>
                        <input type="text" id="nombre" name="nombre" placeholder="Tu nombre completo" required>
                    </div>
                    <div class="campo">
                        <label for="correo">Correo electrónico</label>
                        <input type="email" id="correo" name="correo" placeholder="correo@ejemplo.com" required>
                    </div>
                    <div class="campo">
                        <label for="telefono">Teléfono</label>
                        <input type="text" id="telefono" name="telefono" placeholder="Ej: 3001234567" required>
                    </div>
                    <div class="campo">
                        <label for="contraseña">Contraseña</label>
                        <input type="password" id="contraseña" name="contraseña" placeholder="Crea una contraseña" required>
                    </div>
                    <div class="campo">
                        <label for="confirmar_contraseña">Confirmar contraseña</label>
                        <input type="password" id="confirmar_contraseña" name="confirmar_contraseña" placeholder="Repite tu contraseña" required>
                    </div>
                    <button type="submit" class="btn-principal">Registrarse</button>
                </form>

                <p class="estado-bd-texto">• Conectado a la base de datos compartida</p>
                <p class="enlace-secundario">¿Ya tienes cuenta? <a href="login.php">Iniciar sesión aquí</a></p>
            </div>
        </section>
    </div>
</body>
</html>