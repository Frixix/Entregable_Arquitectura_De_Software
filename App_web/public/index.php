<?php
if (session_status() === PHP_SESSION_NONE) {
    session_start();
}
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

// Datos base de escenarios (puedes conectarlos a la tabla `canchas` si la tienes)
$canchas = [
    [
        'nombre' => 'Cancha Multiple A',
        'deporte' => 'Microfutbol / Baloncesto',
        'estado' => 'Disponible',
        'icono' => '⚽',
        'clase_icono' => '',
        'tarifa_inst' => '$17.500 / h',
        'tarifa_ext' => '$35.000 / h',
        'nota' => 'Calzado deportivo limpio obligatorio; no ingreso de alimentos.'
    ],
    [
        'nombre' => 'Cancha Sintetica Norte',
        'deporte' => 'Futbol 5',
        'estado' => 'Disponible',
        'icono' => '⚽',
        'clase_icono' => '',
        'tarifa_inst' => '$30.000 / h',
        'tarifa_ext' => '$60.000 / h',
        'nota' => 'Guayos de multitaco permitidos; no taches metalicos.'
    ],
    [
        'nombre' => 'Coliseo Voleibol 1',
        'deporte' => 'Voleibol',
        'estado' => 'Mantenimiento',
        'icono' => '🏐',
        'clase_icono' => 'azul',
        'tarifa_inst' => '$12.500 / h',
        'tarifa_ext' => '$25.000 / h',
        'nota' => 'En revision de piso y malla; no disponible para reservas.'
    ]
];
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
                    <div class="kpi-value">2</div>
                </div>
                <div class="kpi-card naranja">
                    <div class="kpi-label"><span class="dot naranja"></span> Reservada</div>
                    <div class="kpi-value">0</div>
                </div>
                <div class="kpi-card azul">
                    <div class="kpi-label"><span class="dot azul"></span> En uso</div>
                    <div class="kpi-value">0</div>
                </div>
                <div class="kpi-card rojo">
                    <div class="kpi-label"><span class="dot rojo"></span> Mantenimiento</div>
                    <div class="kpi-value">1</div>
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