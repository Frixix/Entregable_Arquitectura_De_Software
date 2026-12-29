<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.php");
    exit;
}

// 1. Validar formato de fecha (YYYY-MM-DD); si no es válida, usar hoy
$fecha_input = trim($_GET['fecha'] ?? '');
$fecha_dt = DateTime::createFromFormat('Y-m-d', $fecha_input);
if ($fecha_dt && $fecha_dt->format('Y-m-d') === $fecha_input) {
    $fecha_seleccionada = $fecha_input;
} else {
    $fecha_seleccionada = date('Y-m-d');
}

// 2. Consulta preparada para evitar inyección SQL
$stmt = mysqli_prepare(
    $conexion,
    "SELECT c.id_cancha, c.nombre, c.deporte, c.tarifa, c.restricciones,
            h.id_horario, h.hora_inicio, h.hora_fin
     FROM canchas c
     JOIN horarios h ON c.id_cancha = h.id_cancha
     WHERE c.estado = 'DISPONIBLE'
       AND h.activo = 1
       AND NOT EXISTS (
           SELECT 1 FROM reservas r
           WHERE r.id_cancha = c.id_cancha
             AND r.id_horario = h.id_horario
             AND r.fecha_reserva = ?
             AND r.estado NOT IN ('CANCELADA')
       )
     ORDER BY c.nombre, h.hora_inicio"
);
mysqli_stmt_bind_param($stmt, "s", $fecha_seleccionada);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');

$nombre_usuario = $e($_SESSION['nombre'] ?? 'Usuario');
$es_admin = (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR');

// Iniciales para el avatar del sidebar
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'U'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Nueva reserva</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=3">
</head>
<body>
    <div class="app-layout">
        <aside class="sidebar">
            <div class="sidebar-brand">
                <div class="sidebar-brand-icon">⚽</div>
                <div>
                    <h2>CanchasCUN</h2>
                    <span>Reservas deportivas</span>
                </div>
            </div>

            <div class="sidebar-menu-label">MENÚ</div>
            <nav class="sidebar-nav">
                <a href="../../public/index.php" class="sidebar-link">🏟️ Escenarios</a>
                <a href="disponibilidad.php" class="sidebar-link activo">+ Nueva reserva</a>
                <a href="mis_reservas.php" class="sidebar-link">📋 Mis reservas</a>
                <?php if ($es_admin): ?>
                    <a href="admin_panel.php" class="sidebar-link">📊 Panel / Reportes</a>
                <?php endif; ?>
            </nav>

            <div class="sidebar-user">
                <div class="sidebar-user-info">
                    <div class="user-avatar"><?php echo $e($iniciales); ?></div>
                    <div>
                        <div class="user-name"><?php echo $nombre_usuario; ?></div>
                        <div class="user-role"><?php echo $es_admin ? 'Administrador' : 'Institucional'; ?></div>
                    </div>
                </div>
                <a href="../controllers/cerrar_sesion.php" class="btn-cerrar-sesion">Cerrar sesión</a>
            </div>
        </aside>

        <main class="main-content">
            <header class="page-header">
                <div>
                    <h1>Nueva reserva</h1>
                    <p>Consulta la disponibilidad de canchas por fecha y elige tu horario</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <section class="card">
                <?php if (isset($_GET['error'])): ?>
                    <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
                <?php endif; ?>

                <form method="GET" action="disponibilidad.php" class="filtro-barra">
                    <label for="fecha">Selecciona la fecha:</label>
                    <input type="date" id="fecha" name="fecha" value="<?php echo $e($fecha_seleccionada); ?>" required>
                    <button type="submit" class="btn-principal btn-auto">Consultar</button>
                </form>

                <?php if ($resultado && mysqli_num_rows($resultado) > 0): ?>
                    <div class="tabla-wrapper">
                        <table class="tabla-canchas">
                            <thead>
                                <tr>
                                    <th>Cancha</th>
                                    <th>Deporte</th>
                                    <th>Horario</th>
                                    <th>Tarifa</th>
                                    <th>Restricciones</th>
                                    <th>Acción</th>
                                </tr>
                            </thead>
                            <tbody>
                                <?php while ($fila = mysqli_fetch_assoc($resultado)): ?>
                                <tr>
                                    <td><strong><?php echo $e($fila['nombre']); ?></strong></td>
                                    <td><?php echo $e($fila['deporte']); ?></td>
                                    <td><?php echo $e(substr($fila['hora_inicio'], 0, 5) . ' – ' . substr($fila['hora_fin'], 0, 5)); ?></td>
                                    <td><strong>$<?php echo number_format((float) $fila['tarifa'], 0, ',', '.'); ?></strong></td>
                                    <td><?php echo $e($fila['restricciones']); ?></td>
                                    <td>
                                        <a href="../controllers/realizar_reserva.php?id_cancha=<?php echo (int) $fila['id_cancha']; ?>&id_horario=<?php echo (int) $fila['id_horario']; ?>&fecha=<?php echo urlencode($fecha_seleccionada); ?>" class="btn-reservar-sm">Reservar</a>
                                    </td>
                                </tr>
                                <?php endwhile; ?>
                            </tbody>
                        </table>
                    </div>
                <?php else: ?>
                    <p style="color: var(--texto-secundario); padding: 12px 0;">No hay canchas disponibles para la fecha seleccionada.</p>
                <?php endif; ?>
            </section>
        </main>
    </div>
</body>
</html>
<?php mysqli_stmt_close($stmt); ?>