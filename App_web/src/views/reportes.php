<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.php");
    exit;
}

$es_admin = (($_SESSION['tipo_usuario'] ?? '') === 'ADMINISTRADOR');

// =========================================================
// 1. EXPORTAR CSV (si el usuario presiona el botón)
// =========================================================
if (isset($_GET['exportar']) && $_GET['exportar'] === 'csv') {
    header('Content-Type: text/csv; charset=utf-8');
    header('Content-Disposition: attachment; filename="reporte_canchascun_' . date('Y-m-d') . '.csv"');

    $salida = fopen('php://output', 'w');
    // BOM UTF-8 para que Excel muestre bien las tildes
    fprintf($salida, chr(0xEF) . chr(0xBB) . chr(0xBF));
    fputcsv($salida, ['ID Reserva', 'Fecha', 'Cancha', 'Deporte', 'Horario', 'Usuario', 'Tipo', 'Estado', 'Tarifa']);

    $sql_csv = "SELECT r.id_reserva, r.fecha_reserva, c.nombre AS cancha, c.deporte,
                       CONCAT(LEFT(h.hora_inicio, 5), ' - ', LEFT(h.hora_fin, 5)) AS horario,
                       u.nombre_completo, u.tipo_usuario, r.estado, c.tarifa
                FROM reservas r
                JOIN canchas c ON r.id_cancha = c.id_cancha
                JOIN horarios h ON r.id_horario = h.id_horario
                JOIN usuarios u ON r.id_usuario = u.id_usuario
                WHERE r.estado NOT IN ('CANCELADA')
                ORDER BY r.fecha_reserva DESC";
    $res_csv = mysqli_query($conexion, $sql_csv);
    if ($res_csv) {
        while ($row = mysqli_fetch_assoc($res_csv)) {
            fputcsv($salida, $row);
        }
    }
    fclose($salida);
    exit;
}

// =========================================================
// 2. CONSULTAS DE MÉTRICAS (sin reservas canceladas)
// =========================================================
$total_reservas = 0;
$horas_reservadas = 0;
$horas_consumidas = 0;
$recaudo_estimado = 0.0;

$sql_kpi = "SELECT COUNT(*) AS total,
                   COALESCE(SUM(c.tarifa), 0) AS recaudo,
                   SUM(CASE WHEN r.estado = 'FINALIZADA' THEN 1 ELSE 0 END) AS finalizadas
            FROM reservas r
            JOIN canchas c ON r.id_cancha = c.id_cancha
            WHERE r.estado NOT IN ('CANCELADA')";
$res_kpi = mysqli_query($conexion, $sql_kpi);
if ($res_kpi && $kpi = mysqli_fetch_assoc($res_kpi)) {
    $total_reservas = (int) $kpi['total'];
    $horas_reservadas = $total_reservas; // 1 bloque = 1 h
    $horas_consumidas = (int) $kpi['finalizadas'];
    $recaudo_estimado = (float) $kpi['recaudo'];
}

// Reservas por tipo de usuario
$por_tipo = ['Institucional' => 0, 'Externo' => 0];
$sql_tipo = "SELECT u.tipo_usuario, COUNT(*) AS cantidad
             FROM reservas r
             JOIN usuarios u ON r.id_usuario = u.id_usuario
             WHERE r.estado NOT IN ('CANCELADA')
             GROUP BY u.tipo_usuario";
$res_tipo = mysqli_query($conexion, $sql_tipo);
if ($res_tipo) {
    while ($row = mysqli_fetch_assoc($res_tipo)) {
        $tipo_bd = strtoupper(trim($row['tipo_usuario'] ?? ''));
        if ($tipo_bd === 'EXTERNO') {
            $por_tipo['Externo'] += (int) $row['cantidad'];
        } else {
            $por_tipo['Institucional'] += (int) $row['cantidad'];
        }
    }
}
$max_tipo = max(1, $total_reservas);

// Horas reservadas por cancha
$por_cancha = [];
$sql_cancha = "SELECT c.nombre,
                      SUM(CASE WHEN r.id_reserva IS NOT NULL AND r.estado NOT IN ('CANCELADA') THEN 1 ELSE 0 END) AS horas
               FROM canchas c
               LEFT JOIN reservas r ON c.id_cancha = r.id_cancha
               GROUP BY c.id_cancha, c.nombre
               ORDER BY c.nombre";
$res_cancha = mysqli_query($conexion, $sql_cancha);
$max_horas = 1;
if ($res_cancha) {
    while ($row = mysqli_fetch_assoc($res_cancha)) {
        $h = (int) $row['horas'];
        if ($h > $max_horas) $max_horas = $h;
        $por_cancha[] = [
            'nombre' => $row['nombre'],
            'horas' => $h
        ];
    }
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
$nombre_usuario = $e($_SESSION['nombre'] ?? 'Usuario');
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'U'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Reportes</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=7">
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
                <a href="reportes.php" class="sidebar-link activo">📊 Reportes</a>
                <?php if ($es_admin): ?>
                    <a href="admin_panel.php" class="sidebar-link">⚙️ Administración</a>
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
                    <h1>Reportes</h1>
                    <p>Ocupación, consumo y recaudo (sin reservas canceladas)</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <section class="kpi-grid">
                <div class="kpi-card verde">
                    <div class="kpi-label"><span class="dot verde"></span> Reservas</div>
                    <div class="kpi-value"><?php echo $total_reservas; ?></div>
                </div>
                <div class="kpi-card azul">
                    <div class="kpi-label"><span class="dot azul"></span> Horas reservadas</div>
                    <div class="kpi-value"><?php echo $horas_reservadas; ?> h</div>
                </div>
                <div class="kpi-card morado">
                    <div class="kpi-label"><span class="dot morado"></span> Horas consumidas</div>
                    <div class="kpi-value"><?php echo $horas_consumidas; ?> h</div>
                </div>
                <div class="kpi-card naranja">
                    <div class="kpi-label"><span class="dot naranja"></span> Recaudo estimado</div>
                    <div class="kpi-value">$<?php echo number_format($recaudo_estimado, 0, ',', '.'); ?></div>
                </div>
            </section>

            <section class="reportes-grid">
                <div class="card">
                    <h3 style="margin-bottom: 18px; font-size: 17px;">Reservas por tipo de usuario</h3>
                    <?php foreach ($por_tipo as $label => $cantidad): ?>
                        <?php $pct = $total_reservas > 0 ? round(($cantidad / $max_tipo) * 100) : 0; ?>
                        <div class="progreso-item">
                            <div class="progreso-header">
                                <span><?php echo $e($label); ?></span>
                                <strong><?php echo $cantidad; ?></strong>
                            </div>
                            <div class="progreso-track">
                                <div class="progreso-fill <?php echo $label === 'Externo' ? 'naranja' : ''; ?>" style="width: <?php echo $pct; ?>%;"></div>
                            </div>
                        </div>
                    <?php endforeach; ?>
                </div>

                <div class="card">
                    <h3 style="margin-bottom: 18px; font-size: 17px;">Horas reservadas por cancha</h3>
                    <?php if (count($por_cancha) > 0): ?>
                        <?php foreach ($por_cancha as $c): ?>
                            <?php $pct = $c['horas'] > 0 ? round(($c['horas'] / $max_horas) * 100) : 0; ?>
                            <div class="progreso-item">
                                <div class="progreso-header">
                                    <span><?php echo $e($c['nombre']); ?></span>
                                    <strong><?php echo $c['horas']; ?> h</strong>
                                </div>
                                <div class="progreso-track">
                                    <div class="progreso-fill azul" style="width: <?php echo $pct; ?>%;"></div>
                                </div>
                            </div>
                        <?php endforeach; ?>
                    <?php else: ?>
                        <p style="color: var(--texto-secundario); font-size: 14px;">No hay canchas registradas.</p>
                    <?php endif; ?>
                </div>
            </section>

            <div class="reportes-footer">
                <a href="reportes.php?exportar=csv" class="btn-principal btn-auto">⬇ Exportar CSV</a>
            </div>
        </main>
    </div>
</body>
</html>