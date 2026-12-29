<?php
require_once '../../config/conexion.php';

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
     ORDER BY r.fecha_reserva DESC"
);

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Panel de Administración - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
    <style>
        .form-estado {
            display: flex;
            align-items: center;
            gap: 6px;
        }
        .form-estado select {
            padding: 5px 8px;
            border-radius: 4px;
            border: 1px solid var(--color-borde);
        }
        .btn-confirmar-estado {
            background-color: var(--color-exito);
            color: #fff;
            border: none;
            padding: 6px 10px;
            border-radius: 4px;
            cursor: pointer;
        }
        .btn-confirmar-estado:hover {
            background-color: var(--color-exito-hover);
        }
    </style>
</head>
<body>
    <header class="barra-superior">
        <h2>🏟️ SIRCD — Panel de Administración</h2>
        <div>
            <span>Bienvenido, <?php echo $e($_SESSION['nombre'] ?? 'Administrador'); ?> (Administrador)</span>
            <a href="../controllers/cerrar_sesion.php" class="btn-salir">Cerrar Sesión</a>
        </div>
    </header>

    <main class="contenedor-principal">
        <a href="../../public/index.php" class="volver">← Volver al menú principal</a>

        <?php echo $mensaje; ?>

        <section class="tarjeta">
            <h3>📊 Todas las Reservas del Sistema</h3>

            <?php if ($reservas && mysqli_num_rows($reservas) > 0): ?>
                <table>
                    <thead>
                        <tr>
                            <th>ID</th>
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
                        <tr>
                            <td><?php echo (int) $fila['id_reserva']; ?></td>
                            <td><?php echo $e($fila['usuario']); ?></td>
                            <td><?php echo $e($fila['cancha']); ?></td>
                            <td><?php echo $e($fila['fecha_reserva']); ?></td>
                            <td><?php echo $e($fila['hora_inicio'] . ' - ' . $fila['hora_fin']); ?></td>
                            <td><strong><?php echo $e($fila['estado']); ?></strong></td>
                            <td>
                                <form method="POST" class="form-estado">
                                    <input type="hidden" name="csrf_token" value="<?php echo $e($_SESSION['csrf_token']); ?>">
                                    <input type="hidden" name="id_reserva" value="<?php echo (int) $fila['id_reserva']; ?>">
                                    <select name="nuevo_estado">
                                        <?php foreach ($estados_permitidos as $estado_opt): ?>
                                            <option value="<?php echo $estado_opt; ?>" <?php echo ($fila['estado'] === $estado_opt) ? 'selected' : ''; ?>>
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
            <?php else: ?>
                <p>Aún no hay reservas registradas en el sistema.</p>
            <?php endif; ?>
        </section>
    </main>
</body>
</html>