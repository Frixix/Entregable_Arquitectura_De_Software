<?php
include 'conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}

// Recibir los datos que vienen desde disponibilidad.php
$id_cancha = $_GET['id_cancha'];
$id_horario = $_GET['id_horario'];
$fecha_reserva = $_GET['fecha'];

// Procesar cuando el usuario confirma la reserva
if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $id_usuario = $_SESSION['id_usuario'];
    $estado = "PENDIENTE";
    
    $stmt = mysqli_prepare($conexion, "INSERT INTO reservas (id_usuario, id_cancha, id_horario, fecha_reserva, estado) VALUES (?, ?, ?, ?, ?)");
    mysqli_stmt_bind_param($stmt, "iiiss", $id_usuario, $id_cancha, $id_horario, $fecha_reserva, $estado);
    
    if (mysqli_stmt_execute($stmt)) {
        header("Location: mis_reservas.php?exito=Reserva realizada correctamente");
        exit;
    } else {
        $error = "Error al realizar la reserva: " . mysqli_error($conexion);
    }
}

// Consultar los datos de la cancha seleccionada
$consulta = "SELECT c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin FROM canchas c JOIN horarios h ON c.id_cancha = h.id_cancha WHERE c.id_cancha = $id_cancha AND h.id_horario = $id_horario";
$resultado = mysqli_query($conexion, $consulta);
$cancha = mysqli_fetch_assoc($resultado);
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Realizar Reserva - SIRCD</title>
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
            max-width: 800px;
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
        .resumen {
            background-color: #f0f8f0;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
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
        <a href="disponibilidad.php?fecha=<?php echo $fecha_reserva; ?>" class="volver">← Volver a disponibilidad</a>
        <div class="tarjeta">
            <h3>📋 Confirmar Reserva</h3>
            <?php if(isset($error)): ?>
                <div class="alerta error"><?php echo $error; ?></div>
            <?php endif; ?>
            <div class="resumen">
                <p><strong>Cancha:</strong> <?php echo $cancha['nombre']; ?></p>
                <p><strong>Deporte:</strong> <?php echo $cancha['deporte']; ?></p>
                <p><strong>Fecha:</strong> <?php echo $fecha_reserva; ?></p>
                <p><strong>Horario:</strong> <?php echo $cancha['hora_inicio'] . " - " . $cancha['hora_fin']; ?></p>
                <p><strong>Tarifa:</strong> $<?php echo number_format($cancha['tarifa']); ?></p>
            </div>
            <form method="POST">
                <button type="submit" class="btn-principal">✅ Confirmar Reserva</button>
            </form>
        </div>
    </div>
</body>
</html>
