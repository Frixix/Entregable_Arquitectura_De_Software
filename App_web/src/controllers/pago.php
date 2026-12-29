<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../views/login.php");
    exit;
}

// 1. Validar que el ID exista y sea un entero positivo
$id_reserva = filter_input(INPUT_GET, 'id_reserva', FILTER_VALIDATE_INT);
if (!$id_reserva || $id_reserva <= 0) {
    $msg = urlencode("ID de reserva no válido.");
    header("Location: ../views/mis_reservas.php?error=$msg");
    exit;
}

$id_usuario = (int) $_SESSION['id_usuario'];

// 2. Consulta preparada para obtener la reserva del usuario
$stmt_sel = mysqli_prepare(
    $conexion,
    "SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin, u.nombre_completo
     FROM reservas r
     JOIN canchas c ON r.id_cancha = c.id_cancha
     JOIN horarios h ON r.id_horario = h.id_horario
     JOIN usuarios u ON r.id_usuario = u.id_usuario
     WHERE r.id_reserva = ? AND r.id_usuario = ?"
);
mysqli_stmt_bind_param($stmt_sel, "ii", $id_reserva, $id_usuario);
mysqli_stmt_execute($stmt_sel);
$resultado = mysqli_stmt_get_result($stmt_sel);
$reserva = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt_sel);

if (!$reserva) {
    $msg = urlencode("Reserva no encontrada o no te pertenece.");
    header("Location: ../views/mis_reservas.php?error=$msg");
    exit;
}

$mostrarFactura = false;
$metodo_pago_validado = '';
$error = '';
$metodos_permitidos = ['Tarjeta', 'Transferencia', 'Efectivo'];

if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $metodo_pago = $_POST['metodo_pago'] ?? '';

    if ($reserva['estado'] !== 'PENDIENTE') {
        $error = "Esta reserva ya no se encuentra en estado PENDIENTE.";
    } elseif (!in_array($metodo_pago, $metodos_permitidos, true)) {
        $error = "Método de pago no válido.";
    } else {
        // 3. UPDATE seguro validando dueño y estado PENDIENTE
        $stmt_upd = mysqli_prepare(
            $conexion,
            "UPDATE reservas SET estado = 'CONFIRMADA', metodo_pago = ? WHERE id_reserva = ? AND id_usuario = ? AND estado = 'PENDIENTE'"
        );
        mysqli_stmt_bind_param($stmt_upd, "sii", $metodo_pago, $id_reserva, $id_usuario);
        $ejecutado = mysqli_stmt_execute($stmt_upd);
        $filas = mysqli_stmt_affected_rows($stmt_upd);
        mysqli_stmt_close($stmt_upd);

        if ($ejecutado && $filas > 0) {
            $metodo_pago_validado = $metodo_pago;
            $mostrarFactura = true;
        } else {
            $error = "No se pudo confirmar el pago. Verifica el estado de tu reserva.";
        }
    }
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');

$nombre_usuario = $e($_SESSION['nombre'] ?? 'Usuario');
$es_admin = (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR');

// Iniciales para el avatar del sidebar
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'U'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));
$es_voleibol = (stripos($reserva['deporte'], 'volei') !== false);
$codigo_reserva = 'RES-' . str_pad((string) (int) $reserva['id_reserva'], 4, '0', STR_PAD_LEFT);
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Pago de reserva</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=6">
    <style>
        .pago-card {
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
        .resumen-fila span {
            color: var(--texto-secundario);
        }
        .resumen-total {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 16px 0 20px;
            margin-top: 6px;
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
        .factura-header {
            text-align: center;
            padding-bottom: 16px;
            margin-bottom: 14px;
            border-bottom: 1px dashed var(--borde);
        }
        .factura-header h3 {
            font-size: 20px;
            color: var(--verde-oscuro);
            margin-bottom: 4px;
        }
        .factura-header p {
            font-size: 13px;
            color: var(--texto-secundario);
        }
        .factura-metodo-box {
            background-color: var(--verde-suave);
            color: var(--verde-texto);
            border: 1px solid #c6e6c8;
            border-radius: 10px;
            padding: 14px 16px;
            margin: 16px 0 20px;
            font-size: 13.5px;
            line-height: 1.5;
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
                <a href="../views/disponibilidad.php" class="sidebar-link">+ Nueva reserva</a>
                <a href="../views/mis_reservas.php" class="sidebar-link activo">📋 Mis reservas</a>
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
                    <h1><?php echo $mostrarFactura ? 'Comprobante de pago' : 'Pasarela de pago'; ?></h1>
                    <p><?php echo $mostrarFactura ? 'Tu reserva ha sido confirmada exitosamente' : 'Selecciona tu método de pago para confirmar la reserva'; ?></p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <a href="../views/mis_reservas.php" class="volver-link">← Volver a mis reservas</a>

            <section class="card pago-card">
                <?php if ($error !== ''): ?>
                    <div class="alerta error"><?php echo $e($error); ?></div>
                <?php endif; ?>

                <?php if (!$mostrarFactura): ?>
                    <div class="cancha-header">
                        <div class="cancha-icon <?php echo $es_voleibol ? 'azul' : ''; ?>">
                            <?php echo $es_voleibol ? '🏐' : '⚽'; ?>
                        </div>
                        <div>
                            <h3><?php echo $e($reserva['nombre']); ?></h3>
                            <div class="cancha-meta">
                                <span class="codigo-reserva"><?php echo $e($codigo_reserva); ?></span>
                                <span><?php echo $e($reserva['deporte']); ?></span>
                            </div>
                        </div>
                    </div>

                    <div class="resumen-fila">
                        <span>Usuario</span>
                        <strong><?php echo $e($reserva['nombre_completo']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Fecha</span>
                        <strong><?php echo $e($reserva['fecha_reserva']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Horario</span>
                        <strong><?php echo $e(substr($reserva['hora_inicio'], 0, 5) . ' – ' . substr($reserva['hora_fin'], 0, 5)); ?></strong>
                    </div>

                    <div class="resumen-total">
                        <span>Total a pagar</span>
                        <strong>$<?php echo number_format((float) $reserva['tarifa'], 0, ',', '.'); ?></strong>
                    </div>

                    <form method="POST">
                        <div class="campo">
                            <label for="metodo_pago">Selecciona el método de pago</label>
                            <select id="metodo_pago" name="metodo_pago" required>
                                <option value="Tarjeta">💳 Tarjeta de Crédito / Débito</option>
                                <option value="Transferencia">🏦 Transferencia Bancaria</option>
                                <option value="Efectivo">💵 Efectivo (Ventanilla / Banco)</option>
                            </select>
                        </div>
                        <button type="submit" class="btn-principal">Generar factura</button>
                    </form>
                <?php else: ?>
                    <div class="factura-header">
                        <h3>🧾 FACTURA SIMULADA CanchasCUN</h3>
                        <p>Comprobante N° <strong><?php echo $e($codigo_reserva); ?></strong></p>
                    </div>

                    <div class="resumen-fila">
                        <span>Usuario</span>
                        <strong><?php echo $e($reserva['nombre_completo']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Cancha</span>
                        <strong><?php echo $e($reserva['nombre']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Deporte</span>
                        <strong><?php echo $e($reserva['deporte']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Fecha de reserva</span>
                        <strong><?php echo $e($reserva['fecha_reserva']); ?></strong>
                    </div>
                    <div class="resumen-fila">
                        <span>Horario</span>
                        <strong><?php echo $e(substr($reserva['hora_inicio'], 0, 5) . ' – ' . substr($reserva['hora_fin'], 0, 5)); ?></strong>
                    </div>

                    <div class="resumen-total">
                        <span>Total pagado</span>
                        <strong>$<?php echo number_format((float) $reserva['tarifa'], 0, ',', '.'); ?></strong>
                    </div>

                    <div class="factura-metodo-box">
                        <?php if ($metodo_pago_validado === 'Tarjeta'): ?>
                            <strong>💳 Tarjeta de Crédito / Débito</strong><br>
                            Pago aprobado virtualmente. ¡Tu reserva ha quedado <strong>CONFIRMADA</strong>!
                        <?php elseif ($metodo_pago_validado === 'Transferencia'): ?>
                            <strong>🏦 Transferencia Bancaria</strong><br>
                            Realiza la transferencia al número ficticio: <strong>000-1234-5678</strong>. ¡Tu reserva ha quedado <strong>CONFIRMADA</strong>!
                        <?php elseif ($metodo_pago_validado === 'Efectivo'): ?>
                            <strong>💵 Efectivo</strong><br>
                            Debes acercarte a la ventanilla del coliseo o al banco autorizado para realizar el pago. ¡Tu reserva ha quedado <strong>CONFIRMADA</strong>!
                        <?php endif; ?>
                    </div>

                    <a href="../views/mis_reservas.php" class="btn-principal">Ir a mis reservas</a>
                <?php endif; ?>
            </section>
        </main>
    </div>
</body>
</html>