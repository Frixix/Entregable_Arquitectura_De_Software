<?php
include 'conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}

$fecha_seleccionada = isset($_GET['fecha']) ? $_GET['fecha'] : date('Y-m-d');

// Consultar canchas disponibles y sus horarios, excluyendo las ya reservadas
$consulta = "
SELECT c.id_cancha, c.nombre, c.deporte, c.tarifa, c.restricciones, h.id_horario, h.hora_inicio, h.hora_fin
FROM canchas c
JOIN horarios h ON c.id_cancha = h.id_cancha
WHERE c.estado = 'DISPONIBLE'
AND h.activo = 1
AND NOT EXISTS (
    SELECT 1 FROM reservas r
    WHERE r.id_cancha = c.id_cancha
    AND r.id_horario = h.id_horario
    AND r.fecha_reserva = '$fecha_seleccionada'
    AND r.estado NOT IN ('CANCELADA')
)
ORDER BY c.nombre, h.hora_inicio
";

$resultado = mysqli_query($conexion, $consulta);
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Consultar Disponibilidad - SIRCD</title>
    <link rel="stylesheet" href="estilos.css">
    <style>
        .barra-superior {
            background-color: #2c5f2d;
            color: white;
            padding: 15px 25px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        .btn-salir {
            background-color: #c53030;
            color: white;
            padding: 8px 14px;
            text-decoration: none;
            border-radius: 6px;
        }
        .contenedor-principal {
            padding: 30px;
            max-width: 1200px;
            margin: 0 auto;
        }
        .tarjeta {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 16px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        .form-fecha {
            margin-bottom: 20px;
        }
        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }
        th, td {
            padding: 12px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background-color: #2c5f2d;
            color: white;
        }
        .btn-reservar {
            background-color: #27ae60;
            color: white;
            padding: 7px 12px;
            text-decoration: none;
            border-radius: 6px;
        }
        .volver {
            display: inline-block;
            margin-bottom: 15px;
            color: #2c5f2d;
            text-decoration: none;
            font-weight: 600;
        }
    </style>
</head>
<body>
    <div class="barra-superior">
        <h2>🏟️ SIRCD</h2>
        <div>
            <span>Bienvenido, <?php echo $_SESSION['nombre']; ?></span>
            <a href="cerrar_sesion.php" class="btn-salir">Cerrar Sesión</a>
        </div>
    </div>

    <div class="contenedor-principal">
        <a href="index.php" class="volver">← Volver al menú principal</a>
        <div class="tarjeta">
            <h3>🔍 Consultar Disponibilidad de Canchas</h3>
            <div class="form-fecha">
                <form method="GET" action="disponibilidad.php">
                    <label for="fecha">Selecciona la fecha:</label>
                    <input type="date" id="fecha" name="fecha" value="<?php echo $fecha_seleccionada; ?>" required>
                    <button type="submit" class="btn-principal">Consultar</button>
                </form>
            </div>

            <?php if(mysqli_num_rows($resultado) > 0): ?>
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
                        <?php while($fila = mysqli_fetch_assoc($resultado)): ?>
                        <tr>
                            <td><?php echo $fila['nombre']; ?></td>
                            <td><?php echo $fila['deporte']; ?></td>
                            <td><?php echo $fila['hora_inicio'] . " - " . $fila['hora_fin']; ?></td>
                            <td>$<?php echo number_format($fila['tarifa']); ?></td>
                            <td><?php echo $fila['restricciones']; ?></td>
                            <td>
                                <a href="realizar_reserva.php?id_cancha=<?php echo $fila['id_cancha']; ?>&id_horario=<?php echo $fila['id_horario']; ?>&fecha=<?php echo $fecha_seleccionada; ?>" class="btn-reservar">Reservar</a>
                            </td>
                        </tr>
                        <?php endwhile; ?>
                    </tbody>
                </table>
            <?php else: ?>
                <p>No hay canchas disponibles para la fecha seleccionada.</p>
            <?php endif; ?>
        </div>
    </div>
</body>
</html>
