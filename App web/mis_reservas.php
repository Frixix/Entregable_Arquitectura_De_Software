<?php
include 'conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}

$id_usuario = $_SESSION['id_usuario'];

$consulta = "
SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre, c.deporte, h.hora_inicio, h.hora_fin
FROM reservas r
JOIN canchas c ON r.id_cancha = c.id_cancha
JOIN horarios h ON r.id_horario = h.id_horario
WHERE r.id_usuario = $id_usuario
ORDER BY r.fecha_reserva DESC
";

$resultado = mysqli_query($conexion, $consulta);
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mis Reservas - SIRCD</title>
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
        }
        .volver {
            display: inline-block;
            margin-bottom: 15px;
            color: #2c5f2d;
            text-decoration: none;
            font-weight: 600;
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
            <h3>📅 Mis Reservas</h3>
            <?php if(isset($_GET['exito'])): ?>
                <div class="alerta exito"><?php echo $_GET['exito']; ?></div>
            <?php endif; ?>
            <?php if(isset($_GET['error'])): ?>
                <div class="alerta error"><?php echo $_GET['error']; ?></div>
            <?php endif; ?>
            
            <?php if(mysqli_num_rows($resultado) > 0): ?>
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
                        <?php while($fila = mysqli_fetch_assoc($resultado)): ?>
                        <tr>
                            <td><?php echo $fila['nombre']; ?></td>
                            <td><?php echo $fila['deporte']; ?></td>
                            <td><?php echo $fila['fecha_reserva']; ?></td>
                            <td><?php echo $fila['hora_inicio'] . " - " . $fila['hora_fin']; ?></td>
                            <td><?php echo $fila['estado']; ?></td>
                            <td>
                                <?php if ($fila['estado'] == 'PENDIENTE'): ?>
                                    <a href="pago.php?id_reserva=<?php echo $fila['id_reserva']; ?>" style="color:#27ae60; font-weight:bold; text-decoration:none;">💳 Pagar</a>
                                    <br>
                                    <a href="cancelar_reserva.php?id_reserva=<?php echo $fila['id_reserva']; ?>" onclick="return confirm('¿Seguro que quieres cancelar esta reserva?')" style="color:#c53030; font-weight:bold; text-decoration:none;">Cancelar</a>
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
    </div>
</body>
</html>

