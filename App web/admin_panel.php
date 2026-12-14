<?php
include 'conexion.php';

// Verificar que sea administrador
if (!isset($_SESSION['id_usuario']) || $_SESSION['tipo_usuario'] !== 'ADMINISTRADOR') {
    header("Location: index.php");
    exit;
}

// Cambiar estado de reserva
$mensaje = '';
if (isset($_POST['cambiar_estado'])) {
    $id_reserva = $_POST['id_reserva'];
    $nuevo_estado = $_POST['nuevo_estado'];
    $stmt = mysqli_prepare($conexion, "UPDATE reservas SET estado = ? WHERE id_reserva = ?");
    mysqli_stmt_bind_param($stmt, "si", $nuevo_estado, $id_reserva);
    
    if (mysqli_stmt_execute($stmt)) {
        $mensaje = '<div class="alerta exito">✅ Estado actualizado correctamente</div>';
    } else {
        $mensaje = '<div class="alerta error">❌ Error al actualizar</div>';
    }
}

// Leer todas las reservas del sistema
$reservas = mysqli_query($conexion, "
SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre as cancha, u.nombre_completo as usuario, 
       h.hora_inicio, h.hora_fin
FROM reservas r
JOIN canchas c ON r.id_cancha = c.id_cancha
JOIN usuarios u ON r.id_usuario = u.id_usuario
JOIN horarios h ON r.id_horario = h.id_horario
ORDER BY r.fecha_reserva DESC
");
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Panel de Administración - SIRCD</title>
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
            padding: 10px;
            text-align: left;
            border-bottom: 1px solid #ddd;
        }
        th {
            background-color: #2c5f2d;
            color: white;
        }
        select {
            padding: 5px 8px;
            border-radius: 4px;
            border: 1px solid #ccc;
        }
        button {
            background-color: #27ae60;
            color: white;
            border: none;
            padding: 6px 10px;
            border-radius: 4px;
            cursor: pointer;
            margin-left: 5px;
        }
        button:hover {
            background-color: #219653;
        }
    </style>
</head>
<body>
    <div class="barra-superior">
        <h2>🏟️ SIRCD — Panel de Administración</h2>
        <div>
            <span>Bienvenido, <?php echo $_SESSION['nombre']; ?> (Administrador)</span>
            <a href="cerrar_sesion.php" class="btn-salir">Cerrar Sesión</a>
        </div>
    </div>

    <div class="contenedor-principal">
        <a href="index.php" class="volver">← Volver al menú principal</a>
        
        <?php echo $mensaje; ?>

        <div class="tarjeta">
            <h3>📊 Todas las Reservas del Sistema</h3>
            
            <?php if(mysqli_num_rows($reservas) > 0): ?>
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
                        <?php while($fila = mysqli_fetch_assoc($reservas)): ?>
                        <tr>
                            <td><?php echo $fila['id_reserva']; ?></td>
                            <td><?php echo $fila['usuario']; ?></td>
                            <td><?php echo $fila['cancha']; ?></td>
                            <td><?php echo $fila['fecha_reserva']; ?></td>
                            <td><?php echo $fila['hora_inicio']; ?> - <?php echo $fila['hora_fin']; ?></td>
                            <td><strong><?php echo $fila['estado']; ?></strong></td>
                            <td>
                                <form method="POST" style="display:flex; align-items:center;">
                                    <input type="hidden" name="id_reserva" value="<?php echo $fila['id_reserva']; ?>">
                                    <select name="nuevo_estado">
                                        <option value="PENDIENTE" <?php if($fila['estado']=='PENDIENTE')echo'selected';?>>PENDIENTE</option>
                                        <option value="CONFIRMADA" <?php if($fila['estado']=='CONFIRMADA')echo'selected';?>>CONFIRMADA</option>
                                        <option value="COMPLETADA" <?php if($fila['estado']=='COMPLETADA')echo'selected';?>>COMPLETADA</option>
                                        <option value="CANCELADA" <?php if($fila['estado']=='CANCELADA')echo'selected';?>>CANCELADA</option>
                                    </select>
                                    <button type="submit" name="cambiar_estado">✓</button>
                                </form>
                            </td>
                        </tr>
                        <?php endwhile; ?>
                    </tbody>
                </table>
            <?php else: ?>
                <p>Aún no hay reservas registradas en el sistema.</p>
            <?php endif; ?>
        </div>
    </div>
</body>
</html>
