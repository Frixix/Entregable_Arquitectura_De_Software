<?php
require_once '../../config/conexion.php';

if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.php");
    exit;
}

$id_usuario = (int) $_SESSION['id_usuario'];

// Consulta preparada para obtener las reservas del usuario
$stmt = mysqli_prepare(
    $conexion,
    "SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre, c.deporte, h.hora_inicio, h.hora_fin
     FROM reservas r
     JOIN canchas c ON r.id_cancha = c.id_cancha
     JOIN horarios h ON r.id_horario = h.id_horario
     WHERE r.id_usuario = ?
     ORDER BY r.fecha_reserva DESC, h.hora_inicio DESC"
);
mysqli_stmt_bind_param($stmt, "i", $id_usuario);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);

$reservas = [];
$contadores = [
    'todas' => 0,
    'activas' => 0,
    'finalizadas' => 0,
    'canceladas' => 0
];

while ($fila = mysqli_fetch_assoc($resultado)) {
    $estado = strtoupper(trim($fila['estado']));
    $contadores['todas']++;

    if ($estado === 'CANCELADA') {
        $categoria = 'canceladas';
        $contadores['canceladas']++;
    } elseif ($estado === 'FINALIZADA') {
        $categoria = 'finalizadas';
        $contadores['finalizadas']++;
    } else {
        // PENDIENTE, CONFIRMADA, PAGADA, EN_CURSO
        $categoria = 'activas';
        $contadores['activas']++;
    }

    $fila['categoria'] = $categoria;
    $fila['estado_upper'] = $estado;
    $reservas[] = $fila;
}
mysqli_stmt_close($stmt);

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
    <title>CanchasCUN - Mis reservas</title>
    <link rel="stylesheet" href="../../public/css/estilos.css?v=9">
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
                <a href="mis_reservas.php" class="sidebar-link activo">📋 Mis reservas</a>
                <a href="reportes.php" class="sidebar-link">📊 Reportes</a>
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
                    <h1>Mis reservas</h1>
                    <p>Consulta y cancela tus reservas</p>
                </div>
                <div class="badge-bd">• Conectado a la base de datos (sircd)</div>
            </header>

            <?php if (isset($_GET['exito'])): ?>
                <div class="alerta exito"><?php echo $e($_GET['exito']); ?></div>
            <?php endif; ?>
            <?php if (isset($_GET['error'])): ?>
                <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
            <?php endif; ?>

            <div class="reservas-toolbar">
                <div class="tabs-filtro" role="tablist">
                    <button type="button" class="tab-btn activo" data-filtro="todas">
                        Todas (<?php echo $contadores['todas']; ?>)
                    </button>
                    <button type="button" class="tab-btn" data-filtro="activas">
                        Activas (<?php echo $contadores['activas']; ?>)
                    </button>
                    <button type="button" class="tab-btn" data-filtro="finalizadas">
                        Finalizadas (<?php echo $contadores['finalizadas']; ?>)
                    </button>
                    <button type="button" class="tab-btn" data-filtro="canceladas">
                        Canceladas (<?php echo $contadores['canceladas']; ?>)
                    </button>
                </div>

                <a href="disponibilidad.php" class="btn-principal btn-auto">+ Nueva reserva</a>
            </div>

            <?php if (count($reservas) > 0): ?>
                <section class="reservas-lista" id="lista-reservas">
                    <?php foreach ($reservas as $fila): ?>
                        <?php
                        $estado = $fila['estado_upper'];
                        $codigo = 'RES-' . str_pad((string) (int) $fila['id_reserva'], 4, '0', STR_PAD_LEFT);
                        $es_voleibol = (stripos($fila['deporte'], 'volei') !== false);

                        if ($estado === 'CANCELADA') {
                            $clase_pill = 'cancelada';
                            $clase_dot = 'gris';
                            $texto_estado = 'Cancelada';
                        } elseif ($estado === 'PENDIENTE') {
                            $clase_pill = 'pendiente';
                            $clase_dot = 'naranja';
                            $texto_estado = 'Pendiente';
                        } elseif ($estado === 'FINALIZADA') {
                            $clase_pill = 'finalizada';
                            $clase_dot = 'verde';
                            $texto_estado = 'Finalizada';
                        } else {
                            $clase_pill = 'confirmada';
                            $clase_dot = 'verde';
                            $texto_estado = ucfirst(strtolower($estado));
                        }
                        ?>
                        <article class="reserva-item" data-categoria="<?php echo $e($fila['categoria']); ?>">
                            <div class="reserva-left">
                                <div class="cancha-icon <?php echo $es_voleibol ? 'azul' : ''; ?>">
                                    <?php echo $es_voleibol ? '🏐' : '⚽'; ?>
                                </div>
                                <div>
                                    <div class="reserva-titulo-row">
                                        <h3><?php echo $e($fila['nombre']); ?></h3>
                                        <span class="codigo-reserva"><?php echo $e($codigo); ?></span>
                                    </div>
                                    <div class="reserva-meta">
                                        <span>📅 <?php echo $e($fila['fecha_reserva']); ?></span>
                                        <span>•</span>
                                        <span>🕒 <?php echo $e(substr($fila['hora_inicio'], 0, 5) . ' – ' . substr($fila['hora_fin'], 0, 5)); ?></span>
                                        <span>•</span>
                                        <span><?php echo $e($fila['deporte']); ?></span>
                                    </div>
                                </div>
                            </div>

                            <div class="reserva-right">
                                <span class="pill-estado <?php echo $clase_pill; ?>">
                                    <span class="dot <?php echo $clase_dot; ?>"></span>
                                    <?php echo $e($texto_estado); ?>
                                </span>

                                <?php if ($estado === 'PENDIENTE'): ?>
                                    <div class="reserva-acciones">
                                        <a href="../controllers/pago.php?id_reserva=<?php echo (int) $fila['id_reserva']; ?>" class="btn-reservar-sm">💳 Pagar</a>
                                        <button type="button"
                                                class="btn-cancelar-sm btn-abrir-cancelar"
                                                data-url="../controllers/cancelar_reserva.php?id_reserva=<?php echo (int) $fila['id_reserva']; ?>"
                                                data-cancha="<?php echo $e($fila['nombre']); ?>"
                                                data-codigo="<?php echo $e($codigo); ?>"
                                                style="border: none; cursor: pointer;">
                                            Cancelar
                                        </button>
                                    </div>
                                <?php endif; ?>
                            </div>
                        </article>
                    <?php endforeach; ?>
                </section>
            <?php else: ?>
                <div class="card">
                    <p style="color: var(--texto-secundario);">Aún no tienes ninguna reserva realizada.</p>
                </div>
            <?php endif; ?>
        </main>
    </div>

    <!-- Modal de confirmación para cancelar reserva -->
    <div class="modal-overlay" id="modalCancelar" aria-hidden="true">
        <div class="modal-card" role="dialog" aria-modal="true" aria-labelledby="modalTitulo">
            <div class="modal-icon">⚠️</div>
            <h3 id="modalTitulo">¿Cancelar reserva?</h3>
            <p id="modalTexto">Esta acción liberará el horario seleccionado y no se puede deshacer.</p>
            <div class="modal-acciones">
                <button type="button" class="btn-modal-secundario" id="btnCerrarModal">No, volver</button>
                <a href="#" class="btn-modal-peligro" id="btnConfirmarCancelar">Sí, cancelar</a>
            </div>
        </div>
    </div>

    <script>
        // Filtro por pestañas
        document.querySelectorAll('.tab-btn').forEach(btn => {
            btn.addEventListener('click', () => {
                document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('activo'));
                btn.classList.add('activo');

                const filtro = btn.dataset.filtro;
                document.querySelectorAll('.reserva-item').forEach(item => {
                    if (filtro === 'todas' || item.dataset.categoria === filtro) {
                        item.style.display = 'flex';
                    } else {
                        item.style.display = 'none';
                    }
                });
            });
        });

        // Modal de cancelación
        const modal = document.getElementById('modalCancelar');
        const modalTexto = document.getElementById('modalTexto');
        const btnConfirmar = document.getElementById('btnConfirmarCancelar');
        const btnCerrar = document.getElementById('btnCerrarModal');

        document.querySelectorAll('.btn-abrir-cancelar').forEach(btn => {
            btn.addEventListener('click', () => {
                const url = btn.dataset.url;
                const cancha = btn.dataset.cancha;
                const codigo = btn.dataset.codigo;

                btnConfirmar.href = url;
                modalTexto.innerHTML = `Estás a punto de cancelar tu reserva <strong>${codigo}</strong> en <strong>${cancha}</strong>. El horario quedará libre.`;
                modal.classList.add('abierto');
            });
        });

        function cerrarModal() {
            modal.classList.remove('abierto');
        }

        btnCerrar.addEventListener('click', cerrarModal);

        modal.addEventListener('click', (e) => {
            if (e.target === modal) cerrarModal();
        });

        document.addEventListener('keydown', (e) => {
            if (e.key === 'Escape' && modal.classList.contains('abierto')) {
                cerrarModal();
            }
        });
    </script>
</body>
</html>