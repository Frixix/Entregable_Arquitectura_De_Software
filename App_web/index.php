<?php
session_start();  // ⚠️ ¡SIEMPRE PRIMERO! Antes de cualquier cosa

include 'conexion.php';

// Verificar que el usuario haya iniciado sesión
if (!isset($_SESSION['id_usuario'])) {
    header("Location: login.html");
    exit;
}
?>

<!DOCTYPE html>
<html lang="es">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Inicio - SIRCD</title>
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
            max-width: 1100px;
            margin: 0 auto;
        }
        .tarjeta {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 16px rgba(0,0,0,0.1);
            margin-bottom: 20px;
        }
        .grid-opciones {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-top: 25px;
        }
        .opcion {
            background-color: #f8faf8;
            padding: 25px;
            border-radius: 10px;
            text-align: center;
            text-decoration: none;
            color: #2c5f2d;
            border: 2px solid #2c5f2d;
            transition: 0.3s;
        }
        .opcion:hover {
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
        <div class="tarjeta">
            <h3>Menú Principal</h3>
            <p>Selecciona la opción que deseas realizar:</p>
            <div class="grid-opciones">
                <a href="disponibilidad.php" class="opcion">🔍 Consultar Disponibilidad</a>
                <a href="mis_reservas.php" class="opcion">📅 Mis Reservas</a>
                <?php if ($_SESSION['tipo_usuario'] == 'ADMINISTRADOR'): ?>
                    <a href="admin_panel.php" class="opcion">⚙️ Panel de Administración</a>
                <?php endif; ?>
            </div>
        </div>
    </div>
</body>
</html>
