<?php
require_once '../../config/conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../views/login.php");
    exit;
}

// 1. Validar parámetros GET
$id_cancha = filter_input(INPUT_GET, 'id_cancha', FILTER_VALIDATE_INT);
$id_horario = filter_input(INPUT_GET, 'id_horario', FILTER_VALIDATE_INT);
$fecha_reserva = trim($_GET['fecha'] ?? '');

$fecha_dt = DateTime::createFromFormat('Y-m-d', $fecha_reserva);
$fecha_valida = $fecha_dt && $fecha_dt->format('Y-m-d') === $fecha_reserva;

if (!$id_cancha || $id_cancha <= 0 || !$id_horario || $id_horario <= 0 || !$fecha_valida) {
    $msg = urlencode("Datos de reserva no válidos.");
    header("Location: ../views/disponibilidad.php?error=$msg");
    exit;
}

$error = '';

// 2. Obtener datos de la cancha y horario con consulta preparada
$stmt_cancha = mysqli_prepare(
    $conexion,
    "SELECT c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin
     FROM canchas c
     JOIN horarios h ON c.id_cancha = h.id_cancha
     WHERE c.id_cancha = ? AND h.id_horario = ? AND c.estado = 'DISPONIBLE' AND h.activo = 1
     LIMIT 1"
);
mysqli_stmt_bind_param($stmt_cancha, "ii", $id_cancha, $id_horario);
mysqli_stmt_execute($stmt_cancha);
$resultado = mysqli_stmt_get_result($stmt_cancha);
$cancha = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt_cancha);

if (!$cancha) {
    $msg = urlencode("La cancha o el horario seleccionado no está disponible.");
    header("Location: ../views/disponibilidad.php?fecha=" . urlencode($fecha_reserva) . "&error=$msg");
    exit;
}

// 3. Procesar la reserva usando una transacción
if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $id_usuario = (int) $_SESSION['id_usuario'];
    $estado = "PENDIENTE";

    mysqli_begin_transaction($conexion);

    try {
        // Comprobar con bloqueo (FOR UPDATE) que la cancha siga libre
        $stmt_verif = mysqli_prepare(
            $conexion,
            "SELECT id_reserva FROM reservas
             WHERE id_cancha = ? AND id_horario = ? AND fecha_reserva = ? AND estado NOT IN ('CANCELADA')
             LIMIT 1 FOR UPDATE"
        );
        mysqli_stmt_bind_param($stmt_verif, "iis", $id_cancha, $id_horario, $fecha_reserva);
        mysqli_stmt_execute($stmt_verif);
        mysqli_stmt_store_result($stmt_verif);
        $ocupada = mysqli_stmt_num_rows($stmt_verif) > 0;
        mysqli_stmt_close($stmt_verif);

        if ($ocupada) {
            mysqli_rollback($conexion);
            $error = "¡Lo sentimos! Esta cancha acaba de ser reservada por otro usuario.";
        } else {
            $stmt_ins = mysqli_prepare(
                $conexion,
                "INSERT INTO reservas (id_usuario, id_cancha, id_horario, fecha_reserva, estado)
                 VALUES (?, ?, ?, ?, ?)"
            );
            mysqli_stmt_bind_param($stmt_ins, "iiiss", $id_usuario, $id_cancha, $id_horario, $fecha_reserva, $estado);
            mysqli_stmt_execute($stmt_ins);
            mysqli_stmt_close($stmt_ins);

            mysqli_commit($conexion);
            $msg = urlencode("Reserva realizada correctamente.");
            header("Location: ../views/mis_reservas.php?exito=$msg");
            exit;
        }
    } catch (mysqli_sql_exception $e) {
        mysqli_rollback($conexion);
        error_log("Error al realizar reserva: " . $e->getMessage());
        $error = "Ocurrió un error al realizar la reserva. Intenta nuevamente.";
    }
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Realizar Reserva - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
    <style>
        .resumen {
            background-color: #f0f8f0;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
    </style>
</head>
<body>
    <header class="barra-superior">
        <h2>🏟️ SIRCD</h2>
        <div>
            <span>Bienvenido, <?php echo $e($_SESSION['nombre'] ?? 'Usuario'); ?></span>
            <a href="cerrar_sesion.php" class="btn-salir">Cerrar Sesión</a>
        </div>
    </header>

    <main class="contenedor-principal" style="max-width: 800px;">
        <a href="../views/disponibilidad.php?fecha=<?php echo urlencode($fecha_reserva); ?>" class="volver">← Volver a disponibilidad</a>
        <div class="tarjeta">
            <h3>📋 Confirmar Reserva</h3>
            <?php if ($error !== ''): ?>
                <div class="alerta error"><?php echo $e($error); ?></div>
            <?php endif; ?>
            <div class="resumen">
                <p><strong>Cancha:</strong> <?php echo $e($cancha['nombre']); ?></p>
                <p><strong>Deporte:</strong> <?php echo $e($cancha['deporte']); ?></p>
                <p><strong>Fecha:</strong> <?php echo $e($fecha_reserva); ?></p>
                <p><strong>Horario:</strong> <?php echo $e($cancha['hora_inicio'] . " - " . $cancha['hora_fin']); ?></p>
                <p><strong>Tarifa:</strong> $<?php echo number_format((float) $cancha['tarifa']); ?></p>
            </div>
            <form method="POST">
                <button type="submit" class="btn-principal">✅ Confirmar Reserva</button>
            </form>
        </div>
    </main>
</body>
</html>