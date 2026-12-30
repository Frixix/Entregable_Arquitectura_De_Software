<?php
// Sesiones compartidas por la web (cookie) y la app móvil (cabecera X-Sesion).
// Con Supabase se guardan en la tabla `sesiones_web`: en la nube el disco del servidor
// no es permanente y puede haber varias copias de la web atendiendo a la vez.

const DURACION_SESION = 7 * 24 * 3600;

class SesionesEnBD implements SessionHandlerInterface, SessionUpdateTimestampHandlerInterface
{
    public function __construct(private PDO $bd)
    {
    }

    /** En la tabla queda la huella del id: quien lea la tabla no puede usar las sesiones. */
    private function huella(string $id): string
    {
        return hash('sha256', $id);
    }

    public function open(string $path, string $name): bool
    {
        return true;
    }

    public function close(): bool
    {
        return true;
    }

    public function read(string $id): string
    {
        $datos = consultar(
            $this->bd,
            'SELECT datos FROM sesiones_web WHERE id_sesion = ? AND vence_en > now()',
            [$this->huella($id)]
        )->fetchColumn();
        return $datos === false ? '' : $datos;
    }

    public function write(string $id, string $data): bool
    {
        if ($data === '') {
            return true; // visita sin iniciar sesión: no hay nada que guardar
        }
        consultar(
            $this->bd,
            "INSERT INTO sesiones_web (id_sesion, datos, vence_en)
             VALUES (?, ?, now() + CAST(? AS integer) * interval '1 second')
             ON CONFLICT (id_sesion) DO UPDATE SET datos = excluded.datos, vence_en = excluded.vence_en",
            [$this->huella($id), $data, DURACION_SESION]
        );
        return true;
    }

    public function destroy(string $id): bool
    {
        consultar($this->bd, 'DELETE FROM sesiones_web WHERE id_sesion = ?', [$this->huella($id)]);
        return true;
    }

    public function gc(int $max_lifetime): int|false
    {
        return consultar($this->bd, 'DELETE FROM sesiones_web WHERE vence_en < now()')->rowCount();
    }

    public function validateId(string $id): bool
    {
        return $this->read($id) !== '';
    }

    public function updateTimestamp(string $id, string $data): bool
    {
        return $this->write($id, $data);
    }
}

function iniciar_sesion(PDO $bd): void
{
    if (session_status() !== PHP_SESSION_NONE) {
        return;
    }
    ini_set('session.use_strict_mode', '1');
    ini_set('session.gc_maxlifetime', (string) DURACION_SESION);
    if (usa_postgres()) {
        session_set_save_handler(new SesionesEnBD($bd), true);
    }

    if (defined('ES_API')) {
        // La app móvil no usa cookies: manda el id que recibió al iniciar sesión.
        ini_set('session.use_cookies', '0');
        $id = $_SERVER['HTTP_X_SESION'] ?? '';
        if (preg_match('/^[A-Za-z0-9,-]{22,128}$/', $id)) {
            session_id($id);
        }
    } else {
        $https = ($_SERVER['HTTPS'] ?? '') === 'on' || ($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '') === 'https';
        session_set_cookie_params(['httponly' => true, 'samesite' => 'Lax', 'secure' => $https, 'path' => '/']);
    }
    session_start();
}

/** Guarda en la sesión quién entró, con un id nuevo para evitar la fijación de sesión. */
function abrir_sesion_de(array $usuario): void
{
    session_regenerate_id(true);
    $_SESSION['id_usuario'] = (int) $usuario['id_usuario'];
    $_SESSION['nombre'] = $usuario['nombre_completo'];
    $_SESSION['tipo_usuario'] = $usuario['tipo_usuario'];
}
