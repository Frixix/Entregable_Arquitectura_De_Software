<?php
require_once __DIR__ . '/../config/conexion.php';
require_once __DIR__ . '/../src/models/reservas.php';
header("Cache-Control: no-store, no-cache, must-revalidate, max-age=0");
header("Pragma: no-cache");

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../src/views/login.php");
    exit;
}

$nombre_usuario = htmlspecialchars($_SESSION['nombre'] ?? 'Usuario', ENT_QUOTES, 'UTF-8');
$tipo_usuario = $_SESSION['tipo_usuario'] ?? 'USUARIO';
$es_admin = ($tipo_usuario === 'ADMINISTRADOR');

// Iniciales para el avatar
$partes = preg_split('/\s+/', trim($_SESSION['nombre'] ?? 'U'));
$iniciales = strtoupper(substr($partes[0], 0, 1) . (isset($partes[1]) ? substr($partes[1], 0, 1) : ''));

// Escenarios: se leen de la base de datos, así reflejan lo que se cambie desde el escritorio
$descuentos = descuentos_vigentes($conexion);
$nombres_estado = ['DISPONIBLE' => 'Disponible', 'MANTENIMIENTO' => 'Mantenimiento', 'INACTIVA' => 'Inactiva'];
$pesos = fn($valor) => '$' . number_format((float) $valor, 0, ',', '.') . ' / h';
// Horas ya reservadas hoy en cada cancha, para mostrarlas en su tarjeta
$horas_hoy = [];
foreach (consultar(
    $conexion,
    "SELECT r.id_cancha, h.hora_inicio, h.hora_fin
     FROM reservas r JOIN horarios h ON h.id_horario = r.id_horario
     WHERE r.fecha_reserva = ? AND r.estado <> 'CANCELADA'
     ORDER BY h.hora_inicio",
    [date('Y-m-d')]
) as $r) {
    $horas_hoy[$r['id_cancha']][] = substr($r['hora_inicio'], 0, 5) . '–' . substr($r['hora_fin'], 0, 5);
}

$canchas = [];
foreach (consultar(
    $conexion,
    'SELECT id_cancha, nombre, deporte, tarifa, estado, restricciones FROM canchas ORDER BY nombre'
) as $c) {
    $es_voleibol = stripos($c['deporte'], 'volei') !== false;
    $canchas[] = [
        'nombre' => $c['nombre'],
        'deporte' => $c['deporte'],
        'estado' => $nombres_estado[$c['estado']],
        'icono' => $es_voleibol ? '🏐' : '⚽',
        'clase_icono' => $es_voleibol ? 'azul' : '',
        'tarifa_inst' => $pesos(calcular_cotizacion($c, 'USUARIO', $descuentos)['monto_final']),
        'tarifa_ext' => $pesos($c['tarifa']),
        'nota' => $c['restricciones'] ?? '',
        'reservas_hoy' => $horas_hoy[$c['id_cancha']] ?? [],
    ];
}

// Indicadores de hoy: "En uso" es una reserva confirmada cuyo horario está corriendo.
$total_por_estado = array_count_values(array_column($canchas, 'estado'));
$hoy = consultar(
    $conexion,
    "SELECT COUNT(DISTINCT r.id_cancha) AS reservadas,
            COUNT(DISTINCT CASE WHEN r.estado = 'CONFIRMADA' AND ? BETWEEN h.hora_inicio AND h.hora_fin
                                THEN r.id_cancha END) AS en_uso
     FROM reservas r JOIN horarios h ON h.id_horario = r.id_horario
     WHERE r.fecha_reserva = ? AND r.estado IN ('PENDIENTE', 'CONFIRMADA', 'MODIFICADA')",
    [date('H:i:s'), date('Y-m-d')]
)->fetch();
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>CanchasCUN - Escenarios deportivos</title>
    <link rel="stylesheet" href="css/estilos.css?v=7">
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
                <a href="index.php" class="sidebar-link activo">🏟️ Escenarios</a>
                <a href="../src/views/disponibilidad.php" class="sidebar-link">+ Nueva reserva</a>
                <a href="../src/views/mis_reservas.php" class="sidebar-link">📋 Mis reservas</a>
                <a href="../src/views/reportes.php" class="sidebar-link">📊 Reportes</a>
                <?php if ($es_admin): ?>
                    <a href="../src/views/admin_panel.php" class="sidebar-link">⚙️ Administración</a>
                <?php endif; ?>
            </nav>

            <div class="sidebar-user">
                <div class="sidebar-user-info">
                    <div class="user-avatar"><?php echo htmlspecialchars($iniciales, ENT_QUOTES, 'UTF-8'); ?></div>
                    <div>
                        <div class="user-name"><?php echo $nombre_usuario; ?></div>
                        <div class="user-role"><?php echo $es_admin ? 'Administrador' : 'Institucional'; ?></div>
                    </div>
                </div>
                <a href="../src/controllers/cerrar_sesion.php" class="btn-cerrar-sesion">Cerrar sesión</a>
            </div>
        </aside>

        <main class="main-content">
            <header class="page-header">
                <div>
                    <h1>Escenarios deportivos</h1>
                    <p>Disponibilidad de las canchas en tiempo real</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <section class="kpi-grid">
                <div class="kpi-card verde">
                    <div class="kpi-label"><span class="dot verde"></span> Disponible</div>
                    <div class="kpi-value"><?php echo $total_por_estado['Disponible'] ?? 0; ?></div>
                </div>
                <div class="kpi-card naranja">
                    <div class="kpi-label"><span class="dot naranja"></span> Canchas con reserva hoy</div>
                    <div class="kpi-value"><?php echo $hoy['reservadas']; ?></div>
                </div>
                <div class="kpi-card azul">
                    <div class="kpi-label"><span class="dot azul"></span> En uso</div>
                    <div class="kpi-value"><?php echo $hoy['en_uso']; ?></div>
                </div>
                <div class="kpi-card rojo">
                    <div class="kpi-label"><span class="dot rojo"></span> Mantenimiento</div>
                    <div class="kpi-value"><?php echo $total_por_estado['Mantenimiento'] ?? 0; ?></div>
                </div>
            </section>

            <section class="canchas-grid">
                <?php foreach ($canchas as $c): ?>
                    <?php $disponible = ($c['estado'] === 'Disponible'); ?>
                    <article class="cancha-card">
                        <div class="cancha-header">
                            <div class="cancha-icon <?php echo $c['clase_icono']; ?>"><?php echo $c['icono']; ?></div>
                            <div>
                                <h3><?php echo htmlspecialchars($c['nombre'], ENT_QUOTES, 'UTF-8'); ?></h3>
                                <div class="cancha-meta">
                                    <span class="pill-estado <?php echo $disponible ? 'disponible' : 'mantenimiento'; ?>">
                                        <span class="dot <?php echo $disponible ? 'verde' : 'rojo'; ?>"></span>
                                        <?php echo htmlspecialchars($c['estado'], ENT_QUOTES, 'UTF-8'); ?>
                                    </span>
                                    <span><?php echo htmlspecialchars($c['deporte'], ENT_QUOTES, 'UTF-8'); ?></span>
                                </div>
                            </div>
                        </div>

                        <div class="tarifas-box">
                            <div>
                                <div class="tarifa-label">Institucional</div>
                                <div class="tarifa-valor"><?php echo $c['tarifa_inst']; ?></div>
                            </div>
                            <div>
                                <div class="tarifa-label">Externo</div>
                                <div class="tarifa-valor"><?php echo $c['tarifa_ext']; ?></div>
                            </div>
                        </div>

                        <p class="cancha-nota">ℹ <?php echo htmlspecialchars($c['nota'], ENT_QUOTES, 'UTF-8'); ?></p>
                        <?php if ($c['reservas_hoy']): ?>
                            <p class="cancha-nota">📅 Reservada hoy: <strong><?php echo implode(', ', $c['reservas_hoy']); ?></strong></p>
                        <?php endif; ?>

                        <?php if ($disponible): ?>
                            <a href="../src/views/disponibilidad.php" class="btn-principal">Reservar</a>
                        <?php else: ?>
                            <button class="btn-principal btn-deshabilitado" disabled>Reservar</button>
                        <?php endif; ?>
                    </article>
                <?php endforeach; ?>
            </section>
        </main>
    </div>
</body>
</html>