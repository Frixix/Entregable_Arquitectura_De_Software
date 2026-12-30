<?php
// Arranque común de la API que usa la app móvil: responde siempre en JSON.
define('ES_API', true);
header('Content-Type: application/json; charset=utf-8');

require_once __DIR__ . '/conexion.php';
require_once __DIR__ . '/../src/models/usuarios.php';
require_once __DIR__ . '/../src/models/reservas.php';

function responder(array $datos, int $codigo = 200): never
{
    http_response_code($codigo);
    echo json_encode($datos, JSON_UNESCAPED_UNICODE);
    exit;
}

function fallar(string $mensaje, int $codigo = 400): never
{
    responder(['ok' => false, 'mensaje' => $mensaje], $codigo);
}

set_exception_handler(function (Throwable $e): void {
    if ($e instanceof ErrorReserva) {
        fallar($e->getMessage(), $e->getCode() ?: 400);
    }
    error_log('Error en la API: ' . $e->getMessage());
    fallar('Error interno del servidor', 500);
});

/** Cuerpo JSON de una petición POST. */
function leer_json(): array
{
    if ($_SERVER['REQUEST_METHOD'] !== 'POST') {
        fallar('Método no permitido', 405);
    }
    $datos = json_decode(file_get_contents('php://input'), true);
    return is_array($datos) ? $datos : $_POST;
}

/** Id del usuario que inició sesión. Nunca se toma de lo que diga el teléfono. */
function exigir_sesion(): int
{
    if (!isset($_SESSION['id_usuario'])) {
        fallar('Inicia sesión de nuevo', 401);
    }
    return (int) $_SESSION['id_usuario'];
}
