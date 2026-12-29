<?php
require_once '../../config/conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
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
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Consultar Disponibilidad - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
    <style>
        .form-fecha {
            margin-bottom: 20px;
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
        }
        .form-fecha input[type="date"] {
            padding: 8px 10px;
            border: 1px solid var(--color-borde);
            border-radius: 6px;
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
            <h3>🔍 Consultar Disponibilidad de Canchas</h3>

            <?php if (isset($_GET['error'])): ?>
                <div class="alerta error"><?php echo $e($_GET['error']); ?></div>
            <?php endif; ?>

            <form method="GET" action="disponibilidad.php" class="form-fecha">
                <label for="fecha">Selecciona la fecha:</label>
                <input type="date" id="fecha" name="fecha" value="<?php echo $e($fecha_seleccionada); ?>" required>
                <button type="submit" class="btn-principal" style="width: auto; padding: 9px 18px;">Consultar</button>
            </form>

            <?php if ($resultado && mysqli_num_rows($resultado) > 0): ?>
                <table>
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
                            <td><?php echo $e($fila['nombre']); ?></td>
                            <td><?php echo $e($fila['deporte']); ?></td>
                            <td><?php echo $e($fila['hora_inicio'] . ' - ' . $fila['hora_fin']); ?></td>
                            <td>$<?php echo number_format((float) $fila['tarifa']); ?></td>
                            <td><?php echo $e($fila['restricciones']); ?></td>
                            <td>
                                <a href="../controllers/realizar_reserva.php?id_cancha=<?php echo (int) $fila['id_cancha']; ?>&id_horario=<?php echo (int) $fila['id_horario']; ?>&fecha=<?php echo urlencode($fecha_seleccionada); ?>" class="btn-reservar">Reservar</a>
                            </td>
                        </tr>
                        <?php endwhile; ?>
                    </tbody>
                </table>
            <?php else: ?>
                <p>No hay canchas disponibles para la fecha seleccionada.</p>
            <?php endif; ?>
        </div>
    </main>
</body>
</html>
<?php mysqli_stmt_close($stmt); ?>