<?php
// Usuarios: reglas compartidas por la web y la API.

/** Devuelve el usuario (sin el hash) si las credenciales son correctas; si no, null. */
function validar_credenciales(PDO $bd, string $identificador, string $contrasena): ?array
{
    $usuario = consultar(
        $bd,
        'SELECT id_usuario, tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo
         FROM usuarios
         WHERE (LOWER(correo) = LOWER(?) OR LOWER(codigo_usuario) = LOWER(?)) AND activo = 1
         LIMIT 1',
        [$identificador, $identificador]
    )->fetch();

    if (!$usuario || !password_verify($contrasena, $usuario['password_hash'])) {
        return null;
    }
    unset($usuario['password_hash']);
    return $usuario;
}

function correo_registrado(PDO $bd, string $correo): bool
{
    return (bool) consultar($bd, 'SELECT 1 FROM usuarios WHERE LOWER(correo) = LOWER(?)', [$correo])->fetchColumn();
}

/** Crea la cuenta con rol USUARIO y devuelve sus datos. */
function registrar_usuario(PDO $bd, string $nombre, string $correo, ?string $telefono, string $contrasena): array
{
    $codigo = 'USR-' . date('Ymd') . '-' . strtoupper(bin2hex(random_bytes(3)));
    consultar(
        $bd,
        "INSERT INTO usuarios (tipo_usuario, codigo_usuario, nombre_completo, correo, telefono, password_hash, activo)
         VALUES ('USUARIO', ?, ?, ?, ?, ?, 1)",
        [$codigo, $nombre, $correo, $telefono ?: null, password_hash($contrasena, PASSWORD_BCRYPT)]
    );
    return [
        'id_usuario' => (int) $bd->lastInsertId(),
        'tipo_usuario' => 'USUARIO',
        'codigo_usuario' => $codigo,
        'nombre_completo' => $nombre,
        'correo' => $correo,
        'telefono' => $telefono ?: null,
    ];
}
