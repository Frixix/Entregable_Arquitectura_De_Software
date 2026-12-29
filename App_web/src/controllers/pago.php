<?php
require_once '../../config/conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: ../views/login.php");
    exit;
}

// 1. Validar que el ID exista y sea un entero positivo
$id_reserva = filter_input(INPUT_GET, 'id_reserva', FILTER_VALIDATE_INT);
if (!$id_reserva || $id_reserva <= 0) {
    $msg = urlencode("ID de reserva no válido.");
    header("Location: ../views/mis_reservas.php?error=$msg");
    exit;
}

$id_usuario = (int) $_SESSION['id_usuario'];

// 2. Consulta preparada para obtener la reserva del usuario
$stmt_sel = mysqli_prepare(
    $conexion,
    "SELECT r.id_reserva, r.fecha_reserva, r.estado, c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin, u.nombre_completo
     FROM reservas r
     JOIN canchas c ON r.id_cancha = c.id_cancha
     JOIN horarios h ON r.id_horario = h.id_horario
     JOIN usuarios u ON r.id_usuario = u.id_usuario
     WHERE r.id_reserva = ? AND r.id_usuario = ?"
);
mysqli_stmt_bind_param($stmt_sel, "ii", $id_reserva, $id_usuario);
mysqli_stmt_execute($stmt_sel);
$resultado = mysqli_stmt_get_result($stmt_sel);
$reserva = mysqli_fetch_assoc($resultado);
mysqli_stmt_close($stmt_sel);

if (!$reserva) {
    $msg = urlencode("Reserva no encontrada o no te pertenece.");
    header("Location: ../views/mis_reservas.php?error=$msg");
    exit;
}

$mostrarFactura = false;
$metodo_pago_validado = '';
$error = '';
$metodos_permitidos = ['Tarjeta', 'Transferencia', 'Efectivo'];

if ($_SERVER["REQUEST_METHOD"] === "POST") {
    $metodo_pago = $_POST['metodo_pago'] ?? '';

    if ($reserva['estado'] !== 'PENDIENTE') {
        $error = "Esta reserva ya no se encuentra en estado PENDIENTE.";
    } elseif (!in_array($metodo_pago, $metodos_permitidos, true)) {
        $error = "Método de pago no válido.";
    } else {
        // 3. UPDATE seguro validando dueño y estado PENDIENTE
        $stmt_upd = mysqli_prepare(
            $conexion,
            "UPDATE reservas SET estado = 'CONFIRMADA', metodo_pago = ? WHERE id_reserva = ? AND id_usuario = ? AND estado = 'PENDIENTE'"
        );
        mysqli_stmt_bind_param($stmt_upd, "sii", $metodo_pago, $id_reserva, $id_usuario);
        $ejecutado = mysqli_stmt_execute($stmt_upd);
        $filas = mysqli_stmt_affected_rows($stmt_upd);
        mysqli_stmt_close($stmt_upd);

        if ($ejecutado && $filas > 0) {
            $metodo_pago_validado = $metodo_pago;
            $mostrarFactura = true;
        } else {
            $error = "No se pudo confirmar el pago. Verifica el estado de tu reserva.";
        }
    }
}

$e = fn($v) => htmlspecialchars((string) $v, ENT_QUOTES, 'UTF-8');
?>
<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pago - SIRCD</title>
    <link rel="stylesheet" href="../../public/css/estilos.css">
    <style>
        .resumen {
            background-color: #f0f8f0;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 20px;
        }
        .factura {
            border: 2px solid var(--color-primario);
            padding: 25px;
            border-radius: 12px;
            background-color: #ffffff;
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

    <main class="contenedor-principal" style="max-width: 850px;">
        <a href="../views/mis_reservas.php" class="volver">← Volver a mis reservas</a>
        <div class="tarjeta">
            <?php if ($error !== ''): ?>
                <div class="alerta error"><?php echo $e($error); ?></div>
            <?php endif; ?>

            <?php if (!$mostrarFactura): ?>
                <h3>💰 Pasarela de Pago Ficticia</h3>
                <div class="resumen">
                    <p><strong>Usuario:</strong> <?php echo $e($reserva['nombre_completo']); ?></p>
                    <p><strong>Cancha:</strong> <?php echo $e($reserva['nombre']); ?></p>
                    <p><strong>Deporte:</strong> <?php echo $e($reserva['deporte']); ?></p>
                    <p><strong>Fecha:</strong> <?php echo $e($reserva['fecha_reserva']); ?></p>
                    <p><strong>Horario:</strong> <?php echo $e($reserva['hora_inicio'] . " - " . $reserva['hora_fin']); ?></p>
                    <p><strong>Valor a pagar:</strong> $<?php echo number_format((float) $reserva['tarifa']); ?></p>
                </div>
                <form method="POST">
                    <div class="campo">
                        <label for="metodo_pago"><strong>Selecciona el método de pago:</strong></label>
                        <select id="metodo_pago" name="metodo_pago" required>
                            <option value="Tarjeta">💳 Tarjeta de Crédito / Débito</option>
                            <option value="Transferencia">🏦 Transferencia Bancaria</option>
                            <option value="Efectivo">💵 Efectivo (Ventanilla / Banco)</option>
                        </select>
                    </div>
                    <button type="submit" class="btn-principal">✅ Generar Factura</button>
                </form>
            <?php else: ?>
                <div class="factura">
                    <h3 style="text-align:center;">🧾 FACTURA SIMULADA SIRCD</h3>
                    <hr>
                    <p><strong>Factura N°:</strong> <?php echo $id_reserva; ?></p>
                    <p><strong>Usuario:</strong> <?php echo $e($reserva['nombre_completo']); ?></p>
                    <p><strong>Cancha:</strong> <?php echo $e($reserva['nombre']); ?></p>
                    <p><strong>Deporte:</strong> <?php echo $e($reserva['deporte']); ?></p>
                    <p><strong>Fecha de reserva:</strong> <?php echo $e($reserva['fecha_reserva']); ?></p>
                    <p><strong>Horario:</strong> <?php echo $e($reserva['hora_inicio'] . " - " . $reserva['hora_fin']); ?></p>
                    <p><strong>Total pagado:</strong> $<?php echo number_format((float) $reserva['tarifa']); ?></p>
                    <hr>
                    <?php if ($metodo_pago_validado === 'Tarjeta'): ?>
                        <p><strong>Método:</strong> 💳 Tarjeta de Crédito / Débito</p>
                        <p>✅ Pago aprobado virtualmente.</p>
                    <?php elseif ($metodo_pago_validado === 'Transferencia'): ?>
                        <p><strong>Método:</strong> 🏦 Transferencia Bancaria</p>
                        <p>Realiza la transferencia al número ficticio: <strong>000-1234-5678</strong></p>
                    <?php elseif ($metodo_pago_validado === 'Efectivo'): ?>
                        <p><strong>Método:</strong> 💵 Efectivo</p>
                        <p>Debes acercarte a la ventanilla del coliseo o al banco autorizado para realizar el pago.</p>
                    <?php endif; ?>
                    <br>
                    <p style="text-align:center;"><strong>¡Tu reserva ha quedado CONFIRMADA!</strong></p>
                </div>
                <br>
                <a href="../views/mis_reservas.php" class="volver">← Volver a mis reservas</a>
            <?php endif; ?>
        </div>
    </main>
</body>
</html>