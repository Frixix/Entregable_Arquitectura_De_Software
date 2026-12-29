<?php
// Iniciar sesión de forma segura antes de cualquier salida
if (session_status() === PHP_SESSION_NONE) {
    session_start();
}

// Configuración de conexión (idealmente mover a variables de entorno en producción)
$servidor = "localhost";
$usuario = "root";
$password = "";
$base_datos = "sircd";

// Habilitar excepciones estrictas en mysqli (estándar moderno de PHP)
mysqli_report(MYSQLI_REPORT_ERROR | MYSQLI_REPORT_STRICT);

try {
    $conexion = mysqli_connect($servidor, $usuario, $password, $base_datos);
    mysqli_set_charset($conexion, "utf8mb4");
} catch (mysqli_sql_exception $e) {
    // Guardar el error real en el log del servidor, no exponerlo al usuario
    error_log("Error de conexión a BD ($base_datos): " . $e->getMessage());
    http_response_code(500);
    die("Error interno del servidor. No se pudo conectar a la base de datos.");
}
?>
