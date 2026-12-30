<?php
// Conexión única a la base de datos (web y API) e inicio de sesión.
// Los datos salen de variables de entorno o de App_web/.env; nunca se escriben aquí.

date_default_timezone_set('America/Bogota');

function entorno(string $clave, string $defecto = ''): string
{
    static $archivo = null;
    if ($archivo === null) {
        $archivo = [];
        $ruta = dirname(__DIR__) . '/.env';
        foreach (is_file($ruta) ? file($ruta, FILE_IGNORE_NEW_LINES) : [] as $linea) {
            $linea = trim($linea);
            if ($linea === '' || $linea[0] === '#' || !str_contains($linea, '=')) {
                continue;
            }
            [$k, $v] = explode('=', $linea, 2);
            $archivo[trim($k)] = trim(trim($v), "\"'");
        }
    }
    $valor = getenv($clave);
    return $valor !== false && $valor !== '' ? $valor : ($archivo[$clave] ?? $defecto);
}

function usa_postgres(): bool
{
    return in_array(strtolower(entorno('DB_ENGINE', 'mysql')), ['supabase', 'postgres', 'postgresql'], true);
}

/** Abre la conexión con Supabase (PostgreSQL) o con el MySQL local de XAMPP. */
function conectar(): PDO
{
    $opciones = [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
    ];
    $servidor = entorno('DB_HOST', 'localhost');
    $base = entorno('DB_NAME', 'sircd');

    if (usa_postgres()) {
        // El pooler de Supabase en modo transacción no admite sentencias preparadas con nombre.
        $opciones[PDO::PGSQL_ATTR_DISABLE_PREPARES] = true;
        $dsn = "pgsql:host=$servidor;port=" . entorno('DB_PORT', '5432') . ";dbname=$base;connect_timeout=8;sslmode="
            . entorno('DB_SSL_MODE', 'require');
    } else {
        $opciones[PDO::ATTR_EMULATE_PREPARES] = false;
        $dsn = "mysql:host=$servidor;port=" . entorno('DB_PORT', '3306') . ";dbname=$base;charset=utf8mb4";
    }
    // Un corte breve de internet o de DNS no debe tumbar la página: se intenta hasta tres veces.
    for ($intento = 1; ; $intento++) {
        try {
            return new PDO($dsn, entorno('DB_USER', 'root'), entorno('DB_PASSWORD'), $opciones);
        } catch (PDOException $e) {
            $pasajero = str_contains($e->getMessage(), 'could not translate host name');
            if (!$pasajero || $intento === 3) {
                throw $e;
            }
            sleep($intento);
        }
    }
}

/** Ejecuta una consulta parametrizada y devuelve la sentencia. */
function consultar(PDO $bd, string $sql, array $parametros = []): PDOStatement
{
    $sentencia = $bd->prepare($sql);
    $sentencia->execute($parametros);
    return $sentencia;
}

try {
    $conexion = conectar();
} catch (PDOException $e) {
    // El error real va al log del servidor, no al usuario.
    error_log('Error de conexión a la BD: ' . $e->getMessage());
    http_response_code(500);
    if (defined('ES_API')) {
        header('Content-Type: application/json; charset=utf-8');
        die(json_encode(['ok' => false, 'mensaje' => 'No se pudo conectar a la base de datos.']));
    }
    die('Error interno del servidor. No se pudo conectar a la base de datos.');
}

require_once __DIR__ . '/sesion.php';
iniciar_sesion($conexion);
