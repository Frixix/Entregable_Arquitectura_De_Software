<?php
require_once '../../config/conexion.php';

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
     ORDER BY r.fecha_reserva DESC"
);
mysqli_stmt_bind_param($stmt, "i", $id_usuario);
mysqli_stmt_execute($stmt);
$resultado = mysqli_stmt_get_result($stmt);

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis Reservas - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
    <style>
        .accion-pagar {
            color: var(--color-exito);
            font-weight: bold;
            text-decoration: none;
            display: inline-block;
            margin-bottom: 4px;
        }
        .accion-cancelar {
            color: var(--color-peligro);
            font-weight: bold;
            text-decoration: none;
        }
        .accion-pagar:hover,
        .accion-cancelar:hover {
            text-decoration: underline;
        }
    </style>
</head>
<body>
    <header class="barra-superior">
        <h2>🏟️ SIRCD</h2>
        <div>
            <span>Bienvenido, <?php echo $e($_SESSION['nombre'] ?? 'Usuario'); ?></span>
            <a href="../controllers/cerrar_sesion.php" class="btn-salir">Cerrar Sesión</a>
        </div>
    </header>

    <main class="contenedor-principal">
        <a href="../../public/index.php" class="volver">← Volver al menú principal</a>
        <div class="tarjeta">
            <h3>📅 Mis Reservas</h3>

            <?php if (isset($_GET['exito'])): ?>
                <div class="alerta exito"><?php echo $e($_GET['exito']); ?></div>
            <?php endif; ?>
            <?php if (isset($_GET['error'])): ?>
                <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
            <?php endif; ?>

            <?php if ($resultado && mysqli_num_rows($resultado) > 0): ?>
                <table>
                    <thead>
                        <tr>
                            <th>Cancha</th>
                            <th>Deporte</th>
                            <th>Fecha</th>
                            <th>Horario</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <?php while ($fila = mysqli_fetch_assoc($resultado)): ?>
                        <tr>
                            <td><?php echo $e($fila['nombre']); ?></td>
                            <td><?php echo $e($fila['deporte']); ?></td>
                            <td><?php echo $e($fila['fecha_reserva']); ?></td>
                            <td><?php echo $e($fila['hora_inicio'] . ' - ' . $fila['hora_fin']); ?></td>
                            <td><strong><?php echo $e($fila['estado']); ?></strong></td>
                            <td>
                                <?php if ($fila['estado'] === 'PENDIENTE'): ?>
                                    <a href="../controllers/pago.php?id_reserva=<?php echo (int) $fila['id_reserva']; ?>" class="accion-pagar">💳 Pagar</a>
                                    <br>
                                    <a href="../controllers/cancelar_reserva.php?id_reserva=<?php echo (int) $fila['id_reserva']; ?>"
                                       onclick="return confirm('¿Seguro que quieres cancelar esta reserva?')"
                                       class="accion-cancelar">Cancelar</a>
                                <?php else: ?>
                                    —
                                <?php endif; ?>
                            </td>
                        </tr>
                        <?php endwhile; ?>
                    </tbody>
                </table>
            <?php else: ?>
                <p>Aún no tienes ninguna reserva realizada.</p>
            <?php endif; ?>
        </div>
    </main>
</body>
</html>
<?php mysqli_stmt_close($stmt); ?>