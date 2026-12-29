<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

// Verificar que sea administrador
if (!isset($_SESSION['id_usuario']) || ($_SESSION['tipo_usuario'] ?? '') !== 'ADMINISTRADOR') {
    header("Location: ../../public/index.php");
    exit;
}

// Generar token CSRF si no existe
if (empty($_SESSION['csrf_token'])) {
    $_SESSION['csrf_token'] = bin2hex(random_bytes(32));
}

$estados_permitidos = ['PENDIENTE', 'CONFIRMADA', 'COMPLETADA', 'CANCELADA'];
$mensaje = '';

// Cambiar estado de reserva
if ($_SERVER['REQUEST_METHOD'] === 'POST' && isset($_POST['cambiar_estado'])) {
    $token = $_POST['csrf_token'] ?? '';
    $id_reserva = filter_input(INPUT_POST, 'id_reserva', FILTER_VALIDATE_INT);
    $nuevo_estado = $_POST['nuevo_estado'] ?? '';

    if (!hash_equals($_SESSION['csrf_token'], $token)) {
        $mensaje = '<div class="alerta error">❌ Solicitud no válida (CSRF). Recarga la página e intenta de nuevo.</div>';
    } elseif (!$id_reserva || $id_reserva <= 0 || !in_array($nuevo_estado, $estados_permitidos, true)) {
        $mensaje = '<div class="alerta error">❌ Datos no válidos para actualizar la reserva.</div>';
    } else {
        $stmt = mysqli_prepare($conexion, "UPDATE reservas SET estado = ? WHERE id_reserva = ?");
        mysqli_stmt_bind_param($stmt, "si", $nuevo_estado, $id_reserva);

        if (mysqli_stmt_execute($stmt)) {
            $mensaje = '<div class="alerta exito">✅ Estado actualizado correctamente.</div>';
        } else {
            error_log("Error al actualizar estado de reserva ($id_reserva): " . mysqli_stmt_error($stmt));
            $mensaje = '<div class="alerta error">❌ Error al actualizar el estado.</div>';
        }
        mysqli_stmt_close($stmt);
    }
}

// Leer todas las reservas del sistema
$reservas = mysqli_query(
    $conexion,
    "SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre AS cancha, u.nombre_completo AS usuario,
            h.hora_inicio, h.hora_fin
     FROM reservas r
     JOIN canchas c ON r.id_cancha = c.id_cancha
     JOIN usuarios u ON r.id_usuario = u.id_usuario
     JOIN horarios h ON r.id_horario = h.id_horario
     ORDER BY r.fecha_reserva DESC, h.hora_inicio DESC"
);

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');

$nombre_usuario = $e($_SESSION['nombre'] ?? 'Administrador');
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'A'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Panel de Administración</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=8">
    <style>
        .form-estado {
            display: flex;
            align-items: center;
            gap: 8px;
        }
        .form-estado select {
            padding: 7px 10px;
            border-radius: 8px;
            border: 1px solid var(--borde);
            background-color: var(--blanco);
            font-size: 13px;
            color: var(--texto-principal);
            outline: none;
        }
        .form-estado select:focus {
            border-color: var(--verde-oscuro);
        }
        .btn-confirmar-estado {
            background-color: var(--verde-oscuro);
            color: var(--blanco);
            border: none;
            padding: 7px 12px;
            border-radius: 8px;
            font-size: 13px;
            font-weight: 700;
            cursor: pointer;
            transition: background-color 0.2s;
        }
        .btn-confirmar-estado:hover {
            background-color: var(--verde-hover);
        }
    </style>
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
                <a href="disponibilidad.php" class="sidebar-link">+ Nueva reserva</a>
                <a href="mis_reservas.php" class="sidebar-link">📋 Mis reservas</a>
                <a href="reportes.php" class="sidebar-link">📊 Reportes</a>
                <a href="admin_panel.php" class="sidebar-link activo">⚙️ Administración</a>
            </nav>

            <div class="sidebar-user">
                <div class="sidebar-user-info">
                    <div class="user-avatar"><?php echo $e($iniciales); ?></div>
                    <div>
                        <div class="user-name"><?php echo $nombre_usuario; ?></div>
                        <div class="user-role">Administrador</div>
                    </div>
                </div>
                <a href="../controllers/cerrar_sesion.php" class="btn-cerrar-sesion">Cerrar sesión</a>
            </div>
        </aside>

        <main class="main-content">
            <header class="page-header">
                <div>
                    <h1>Panel de Administración</h1>
                    <p>Supervisa y actualiza el estado de todas las reservas del sistema</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <?php echo $mensaje; ?>

            <section class="card">
                <h3 style="margin-bottom: 18px; font-size: 17px;">Todas las reservas del sistema</h3>

                <?php if ($reservas && mysqli_num_rows($reservas) > 0): ?>
                    <div class="tabla-wrapper">
                        <table class="tabla-canchas">
                            <thead>
                                <tr>
                                    <th>Código</th>
                                    <th>Usuario</th>
                                    <th>Cancha</th>
                                    <th>Fecha</th>
                                    <th>Horario</th>
                                    <th>Estado</th>
                                    <th>Actualizar Estado</th>
                                </tr>
                            </thead>
                            <tbody>
                                <?php while ($fila = mysqli_fetch_assoc($reservas)): ?>
                                    <?php
                                    $estado = strtoupper(trim($fila['estado']));
                                    $codigo = 'RES-' . str_pad((string) (int) $fila['id_reserva'], 4, '0', STR_PAD_LEFT);
                                    if ($estado === 'CANCELADA') {
                                        $clase_pill = 'cancelada';
                                        $clase_dot = 'gris';
                                    } elseif ($estado === 'PENDIENTE') {
                                        $clase_pill = 'pendiente';
                                        $clase_dot = 'naranja';
                                    } else {
                                        $clase_pill = 'confirmada';
                                        $clase_dot = 'verde';
                                    }
                                    ?>
                                    <tr>
                                        <td><span class="codigo-reserva"><?php echo $e($codigo); ?></span></td>
                                        <td><strong><?php echo $e($fila['usuario']); ?></strong></td>
                                        <td><?php echo $e($fila['cancha']); ?></td>
                                        <td><?php echo $e($fila['fecha_reserva']); ?></td>
                                        <td><?php echo $e(substr($fila['hora_inicio'], 0, 5) . ' – ' . substr($fila['hora_fin'], 0, 5)); ?></td>
                                        <td>
                                            <span class="pill-estado <?php echo $clase_pill; ?>">
                                                <span class="dot <?php echo $clase_dot; ?>"></span>
                                                <?php echo $e(ucfirst(strtolower($estado))); ?>
                                            </span>
                                        </td>
                                        <td>
                                            <form method="POST" class="form-estado">
                                                <input type="hidden" name="csrf_token" value="<?php echo $e($_SESSION['csrf_token']); ?>">
                                                <input type="hidden" name="id_reserva" value="<?php echo (int) $fila['id_reserva']; ?>">
                                                <select name="nuevo_estado">
                                                    <?php foreach ($estados_permitidos as $estado_opt): ?>
                                                        <option value="<?php echo $estado_opt; ?>" <?php echo ($estado === $estado_opt) ? 'selected' : ''; ?>>
                                                            <?php echo $estado_opt; ?>
                                                        </option>
                                                    <?php endforeach; ?>
                                                </select>
                                                <button type="submit" name="cambiar_estado" class="btn-confirmar-estado" title="Guardar estado">✓</button>
                                            </form>
                                        </td>
                                    </tr>
                                <?php endwhile; ?>
                            </tbody>
                        </table>
                    </div>
                <?php else: ?>
                    <p style="color: var(--texto-secundario); padding: 12px 0;">Aún no hay reservas registradas en el sistema.</p>
                <?php endif; ?>
            </section>
        </main>
    </div>
</body>
</html>