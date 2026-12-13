<?php
include 'conexion.php';

if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}

$id_reserva = $_GET['id_reserva'];

$consulta = "
SELECT r.id_reserva, r.fecha_reserva, c.nombre, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin, u.nombre_completo
FROM reservas r
JOIN canchas c ON r.id_cancha = c.id_cancha
JOIN horarios h ON r.id_horario = h.id_horario
JOIN usuarios u ON r.id_usuario = u.id_usuario
WHERE r.id_reserva = $id_reserva AND r.id_usuario = ".$_SESSION['id_usuario']."
";
$resultado = mysqli_query($conexion, $consulta);
$reserva = mysqli_fetch_assoc($resultado);

$mostrarFactura = false;

if ($_SERVER["REQUEST_METHOD"] == "POST") {
    $metodo_pago = $_POST['metodo_pago'];
    
    $stmt = mysqli_prepare($conexion, "UPDATE reservas SET estado = 'CONFIRMADA', metodo_pago = ? WHERE id_reserva = ?");
    mysqli_stmt_bind_param($stmt, "si", $metodo_pago, $id_reserva);
    mysqli_stmt_execute($stmt);
    
    $mostrarFactura = true;
}
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Pago - SIRCD</title>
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
            max-width: 850px;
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
        .factura {
            border: 2px solid #2c5f2d;
            padding: 25px;
            border-radius: 12px;
            background-color: #ffffff;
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
        <a href="mis_reservas.php" class="volver">← Volver a mis reservas</a>
        <div class="tarjeta">
            <?php if (!$mostrarFactura): ?>
                <h3>💰 Pasarela de Pago Ficticia</h3>
                <div class="resumen">
                    <p><strong>Usuario:</strong> <?php echo $reserva['nombre_completo']; ?></p>
                    <p><strong>Cancha:</strong> <?php echo $reserva['nombre']; ?></p>
                    <p><strong>Deporte:</strong> <?php echo $reserva['deporte']; ?></p>
                    <p><strong>Fecha:</strong> <?php echo $reserva['fecha_reserva']; ?></p>
                    <p><strong>Horario:</strong> <?php echo $reserva['hora_inicio'] . " - " . $reserva['hora_fin']; ?></p>
                    <p><strong>Valor a pagar:</strong> $<?php echo number_format($reserva['tarifa']); ?></p>
                </div>
                <form method="POST">
                    <label><strong>Selecciona el método de pago:</strong></label>
                    <br><br>
                    <select name="metodo_pago" required>
                        <option value="Tarjeta">💳 Tarjeta de Crédito / Débito</option>
                        <option value="Transferencia">🏦 Transferencia Bancaria</option>
                        <option value="Efectivo">💵 Efectivo (Ventanilla / Banco)</option>
                    </select>
                    <br><br>
                    <button type="submit" class="btn-principal">✅ Generar Factura</button>
                </form>
            <?php else: ?>
                <div class="factura">
                    <h3 style="text-align:center;">🧾 FACTURA SIMULADA SIRCD</h3>
                    <hr>
                    <p><strong>Factura N°:</strong> <?php echo $id_reserva; ?></p>
                    <p><strong>Usuario:</strong> <?php echo $reserva['nombre_completo']; ?></p>
                    <p><strong>Cancha:</strong> <?php echo $reserva['nombre']; ?></p>
                    <p><strong>Deporte:</strong> <?php echo $reserva['deporte']; ?></p>
                    <p><strong>Fecha de reserva:</strong> <?php echo $reserva['fecha_reserva']; ?></p>
                    <p><strong>Horario:</strong> <?php echo $reserva['hora_inicio'] . " - " . $reserva['hora_fin']; ?></p>
                    <p><strong>Total pagado:</strong> $<?php echo number_format($reserva['tarifa']); ?></p>
                    <hr>
                    <?php
                        if($_POST['metodo_pago'] == "Tarjeta"){
                            echo "<p><strong>Método:</strong> 💳 Tarjeta de Crédito / Débito</p>";
                            echo "<p>✅ Pago aprobado virtualmente.</p>";
                        }elseif($_POST['metodo_pago'] == "Transferencia"){
                            echo "<p><strong>Método:</strong> 🏦 Transferencia Bancaria</p>";
                            echo "<p>Realiza la transferencia al número ficticio: <strong>000-1234-5678</strong></p>";
                        }elseif($_POST['metodo_pago'] == "Efectivo"){
                            echo "<p><strong>Método:</strong> 💵 Efectivo</p>";
                            echo "<p>Debes acercarte a la ventanilla del coliseo o al banco autorizado para realizar el pago.</p>";
                        }
                    ?>
                    <br>
                    <p style="text-align:center;"><strong>¡Tu reserva ha quedado CONFIRMADA!</strong></p>
                </div>
                <br>
                <a href="mis_reservas.php" class="volver">← Volver a mis reservas</a>
            <?php endif; ?>
        </div>
    </div>
</body>
</html>
