<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../views/login.php");
    exit;
}

// 1. Validar parámetros GET
$id_cancha = filter_input(INPUT_GET, 'id_cancha', FILTER_VALIDATE_INT);
$id_horario = filter_input(INPUT_GET, 'id_horario', FILTER_VALIDATE_INT);
$fecha_reserva = trim($_GET['fecha'] ?? '');

$fecha_dt = DateTime::createFromFormat('Y-m-d', $fecha_reserva);
$fecha_valida = $fecha_dt && $fecha_dt->format('Y-m-d') === $fecha_reserva;

if (!$id_cancha || $id_cancha <= 0 || !$id_horario || $id_horario <= 0 || !$fecha_valida) {
    $msg = urlencode("Datos de reserva no válidos.");
    header("Location: ../views/disponibilidad.php?error=$msg");
    exit;
}

$error = '';

// 2. Obtener datos de la cancha y horario con consulta preparada
$stmt_cancha = mysqli_prepare(
    $conexion,
    "SELECT c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin
     FROM canchas c
     JOIN horarios h ON c.id_cancha = h.id_cancha
     WHERE c.id_cancha = ? AND h.id_horario = ? AND c.estado = 'DISPONIBLE' AND h.activo = 1
     LIMIT 1"
);
mysqli_stmt_bind_param($stmt_cancha, "ii", $id_cancha, $id_horario);
mysqli_stmt_execute($stmt_cancha);
$resultado = mysqli_stmt_get_result($stmt_cancha);
$cancha = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt_cancha);

if (!$cancha) {
    $msg = urlencode("La cancha o el horario seleccionado no está disponible.");
    header("Location: ../views/disponibilidad.php?fecha=" . urlencode($fecha_reserva) . "&error=$msg");
    exit;
}

// 3. Procesar la reserva usando una transacción
if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $id_usuario = (int) $_SESSION['id_usuario'];
    $estado = "PENDIENTE";

    mysqli_begin_transaction($conexion);

    try {
        // Comprobar con bloqueo (FOR UPDATE) que la cancha siga libre
        $stmt_verif = mysqli_prepare(
            $conexion,
            "SELECT id_reserva FROM reservas
             WHERE id_cancha = ? AND id_horario = ? AND fecha_reserva = ? AND estado NOT IN ('CANCELADA')
             LIMIT 1 FOR UPDATE"
        );
        mysqli_stmt_bind_param($stmt_verif, "iis", $id_cancha, $id_horario, $fecha_reserva);
        mysqli_stmt_execute($stmt_verif);
        mysqli_stmt_store_result($stmt_verif);
        $ocupada = mysqli_stmt_num_rows($stmt_verif) > 0;
        mysqli_stmt_close($stmt_verif);

        if ($ocupada) {
            mysqli_rollback($conexion);
            $error = "¡Lo sentimos! Esta cancha acaba de ser reservada por otro usuario.";
        } else {
            $stmt_ins = mysqli_prepare(
                $conexion,
                "INSERT INTO reservas (id_usuario, id_cancha, id_horario, fecha_reserva, estado)
                 VALUES (?, ?, ?, ?, ?)"
            );
            mysqli_stmt_bind_param($stmt_ins, "iiiss", $id_usuario, $id_cancha, $id_horario, $fecha_reserva, $estado);
            mysqli_stmt_execute($stmt_ins);
            mysqli_stmt_close($stmt_ins);

            mysqli_commit($conexion);
            $msg = urlencode("Reserva realizada correctamente.");
            header("Location: ../views/mis_reservas.php?exito=$msg");
            exit;
        }
    } catch (mysqli_sql_exception $ex) {
        mysqli_rollback($conexion);
        error_log("Error al realizar reserva: " . $ex->getMessage());
        $error = "Ocurrió un error al realizar la reserva. Intenta nuevamente.";
    }
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');

$nombre_usuario = $e($_SESSION['nombre'] ?? 'Usuario');
$es_admin = (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR');

// Iniciales para el avatar del sidebar
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'U'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));
$es_voleibol = (stripos($cancha['deporte'], 'volei') !== false);
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Confirmar reserva</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=5">
    <style>
        .confirmar-card {
            max-width: 560px;
        }
        .resumen-fila {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 11px 0;
            border-bottom: 1px solid var(--borde);
            font-size: 14px;
        }
        .resumen-fila:last-of-type {
            border-bottom: none;
        }
        .resumen-fila span {
            color: var(--texto-secundario);
        }
        .resumen-total {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 18px 0 22px;
            margin-top: 8px;
            border-top: 2px solid var(--borde);
        }
        .resumen-total span {
            font-size: 16px;
            font-weight: 700;
        }
        .resumen-total strong {
            font-size: 26px;
            color: var(--verde-oscuro);
        }
        .volver-link {
            display: inline-block;
            color: var(--texto-secundario);
            text-decoration: none;
            font-size: 13.5px;
            font-weight: 600;
            margin-bottom: 16px;
        }
        .volver-link:hover {
            color: var(--verde-oscuro);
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
                <a href="../views/disponibilidad.php" class="sidebar-link activo">+ Nueva reserva</a>
                <a href="../views/mis_reservas.php" class="sidebar-link">📋 Mis reservas</a>
                <?php if ($es_admin): ?>
                    <a href="../views/admin_panel.php" class="sidebar-link">📊 Panel / Reportes</a>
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
                <a href="cerrar_sesion.php" class="btn-cerrar-sesion">Cerrar sesión</a>
            </div>
        </aside>

        <main class="main-content">
            <header class="page-header">
                <div>
                    <h1>Confirmar reserva</h1>
                    <p>Revisa los detalles antes de confirmar tu horario</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <a href="../views/disponibilidad.php?fecha=<?php echo urlencode($fecha_reserva); ?>" class="volver-link">← Volver a disponibilidad</a>

            <section class="card confirmar-card">
                <div class="cancha-header">
                    <div class="cancha-icon <?php echo $es_voleibol ? 'azul' : ''; ?>">
                        <?php echo $es_voleibol ? '🏐' : '⚽'; ?>
                    </div>
                    <div>
                        <h3><?php echo $e($cancha['nombre']); ?></h3>
                        <span style="font-size: 13px; color: var(--texto-secundario);"><?php echo $e($cancha['deporte']); ?></span>
                    </div>
                </div>

                <?php if ($error !== ''): ?>
                    <div class="alerta error"><?php echo $e($error); ?></div>
                <?php endif; ?>

                <div class="resumen-fila">
                    <span>Cancha</span>
                    <strong><?php echo $e($cancha['nombre']); ?></strong>
                </div>
                <div class="resumen-fila">
                    <span>Deporte</span>
                    <strong><?php echo $e($cancha['deporte']); ?></strong>
                </div>
                <div class="resumen-fila">
                    <span>Fecha</span>
                    <strong><?php echo $e($fecha_reserva); ?></strong>
                </div>
                <div class="resumen-fila">
                    <span>Horario</span>
                    <strong><?php echo $e(substr($cancha['hora_inicio'], 0, 5) . ' – ' . substr($cancha['hora_fin'], 0, 5)); ?></strong>
                </div>
                <div class="resumen-fila">
                    <span>Tipo de usuario</span>
                    <strong><?php echo $es_admin ? 'Administrador' : 'Institucional'; ?></strong>
                </div>

                <div class="resumen-total">
                    <span>Total</span>
                    <strong>$<?php echo number_format((float) $cancha['tarifa'], 0, ',', '.'); ?></strong>
                </div>

                <form method="POST">
                    <button type="submit" class="btn-principal">Confirmar reserva</button>
                </form>
            </section>
        </main>
    </div>
</body>
</html>