<?php
// Reservas: reglas de negocio compartidas por la web y la API del móvil.
// El cálculo de tarifas es el mismo de la app de escritorio (apis/repositorio_sircd.py).

/** Error que se puede mostrar al usuario tal cual. El código es el estado HTTP para la API. */
class ErrorReserva extends RuntimeException
{
}

function descuentos_vigentes(PDO $bd): array
{
    return consultar(
        $bd,
        'SELECT id_descuento, nombre, tipo_usuario_aplicable, id_cancha, deporte, tipo_descuento, valor_descuento
         FROM descuentos_usuarios
         WHERE activo = 1 AND ? BETWEEN fecha_inicio AND fecha_fin',
        [date('Y-m-d')]
    )->fetchAll();
}

/** Tarifa de la cancha por la duración del horario, menos el mejor descuento vigente. */
function calcular_cotizacion(array $cancha, string $tipo_usuario, array $descuentos, float $horas = 1): array
{
    $base = (int) round((float) $cancha['tarifa'] * $horas);
    $tipo = $tipo_usuario === 'ADMINISTRADOR' ? 'USUARIO' : $tipo_usuario;
    $mejor = null;
    $valor = 0;

    foreach ($descuentos as $d) {
        $aplica = in_array($d['tipo_usuario_aplicable'], [$tipo, 'TODOS'], true)
            && ($d['id_cancha'] === null || (int) $d['id_cancha'] === (int) $cancha['id_cancha'])
            && (!$d['deporte'] || strcasecmp(trim($d['deporte']), trim($cancha['deporte'])) === 0);
        if (!$aplica) {
            continue;
        }
        $rebaja = $d['tipo_descuento'] === 'PORCENTAJE'
            ? (int) round($base * (float) $d['valor_descuento'] / 100)
            : (int) round((float) $d['valor_descuento']);
        $rebaja = max(0, min($rebaja, $base));
        if ($rebaja > $valor) {
            $mejor = $d;
            $valor = $rebaja;
        }
    }

    return [
        'tarifa_base' => $base,
        'valor_descuento' => $valor,
        'monto_final' => $base - $valor,
        'id_descuento' => $mejor ? (int) $mejor['id_descuento'] : null,
        'nombre_descuento' => $mejor['nombre'] ?? '',
    ];
}

/** Indica si el horario ya empezó: el mismo día no se reservan horas pasadas. */
function horario_ya_empezo(string $fecha, string $hora_inicio): bool
{
    return $fecha === date('Y-m-d') && $hora_inicio <= date('H:i:s');
}

function horas_entre(string $inicio, string $fin): float
{
    return max(0, (strtotime($fin) - strtotime($inicio)) / 3600);
}

function anotar_historial(PDO $bd, int $id_reserva, ?string $anterior, string $nuevo, string $detalle): void
{
    consultar(
        $bd,
        'INSERT INTO historial_reservas (id_reserva, estado_anterior, estado_nuevo, detalle) VALUES (?, ?, ?, ?)',
        [$id_reserva, $anterior, $nuevo, mb_substr($detalle, 0, 255)]
    );
}

/** Ejecuta la operación completa o no deja ningún cambio. */
function en_transaccion(PDO $bd, callable $operacion): mixed
{
    $bd->beginTransaction();
    try {
        $resultado = $operacion();
        $bd->commit();
        return $resultado;
    } catch (Throwable $e) {
        if ($bd->inTransaction()) {
            $bd->rollBack();
        }
        // 23505 / 23000: el índice único impidió una reserva doble.
        if ($e instanceof PDOException && in_array($e->getCode(), ['23505', '23000'], true)) {
            throw new ErrorReserva('Esta cancha ya fue reservada en ese horario', 409);
        }
        throw $e;
    }
}

function crear_reserva(
    PDO $bd,
    int $id_usuario,
    string $tipo_usuario,
    int $id_cancha,
    int $id_horario,
    string $fecha,
    string $origen
): int {
    $dt = DateTime::createFromFormat('Y-m-d', $fecha);
    if (!$dt || $dt->format('Y-m-d') !== $fecha) {
        throw new ErrorReserva('Datos de reserva no válidos', 400);
    }
    if ($fecha < date('Y-m-d')) {
        throw new ErrorReserva('No se puede reservar en una fecha pasada', 400);
    }

    return en_transaccion($bd, function () use ($bd, $id_usuario, $tipo_usuario, $id_cancha, $id_horario, $fecha, $origen) {
        // Bloquear el horario hace esperar a quien intente reservar el mismo al tiempo.
        $cancha = consultar(
            $bd,
            "SELECT c.id_cancha, c.deporte, c.tarifa, h.hora_inicio, h.hora_fin
             FROM horarios h JOIN canchas c ON c.id_cancha = h.id_cancha
             WHERE h.id_horario = ? AND h.id_cancha = ? AND h.activo = 1 AND c.estado = 'DISPONIBLE'
             FOR UPDATE",
            [$id_horario, $id_cancha]
        )->fetch();
        if (!$cancha) {
            throw new ErrorReserva('La cancha o el horario seleccionado no está disponible', 409);
        }

        if (horario_ya_empezo($fecha, $cancha['hora_inicio'])) {
            throw new ErrorReserva('Ese horario ya empezó. Elige una hora más tarde u otra fecha', 409);
        }

        $ocupada = consultar(
            $bd,
            "SELECT 1 FROM reservas
             WHERE id_cancha = ? AND id_horario = ? AND fecha_reserva = ? AND estado <> 'CANCELADA'",
            [$id_cancha, $id_horario, $fecha]
        )->fetchColumn();
        if ($ocupada) {
            throw new ErrorReserva('Esta cancha ya fue reservada en ese horario', 409);
        }

        $c = calcular_cotizacion(
            $cancha,
            $tipo_usuario,
            descuentos_vigentes($bd),
            horas_entre($cancha['hora_inicio'], $cancha['hora_fin'])
        );
        consultar(
            $bd,
            "INSERT INTO reservas (id_usuario, id_cancha, id_horario, id_descuento, fecha_reserva,
                                   tarifa_base, valor_descuento, monto_final, estado)
             VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'PENDIENTE')",
            [$id_usuario, $id_cancha, $id_horario, $c['id_descuento'], $fecha,
             $c['tarifa_base'], $c['valor_descuento'], $c['monto_final']]
        );
        $id_reserva = (int) $bd->lastInsertId();
        anotar_historial($bd, $id_reserva, null, 'PENDIENTE', "Reserva creada desde $origen");
        return $id_reserva;
    });
}

/** Busca una reserva propia y la bloquea hasta terminar la transacción. */
function reserva_propia(PDO $bd, int $id_reserva, int $id_usuario): array
{
    $reserva = consultar(
        $bd,
        'SELECT id_reserva, estado, monto_final FROM reservas WHERE id_reserva = ? AND id_usuario = ? FOR UPDATE',
        [$id_reserva, $id_usuario]
    )->fetch();
    if (!$reserva) {
        throw new ErrorReserva('Reserva no encontrada', 404);
    }
    return $reserva;
}

function cancelar_reserva(PDO $bd, int $id_reserva, int $id_usuario, string $origen): void
{
    en_transaccion($bd, function () use ($bd, $id_reserva, $id_usuario, $origen) {
        $estado = reserva_propia($bd, $id_reserva, $id_usuario)['estado'];
        if ($estado !== 'PENDIENTE') {
            throw new ErrorReserva('Solo se puede cancelar una reserva PENDIENTE', 409);
        }
        $detalle = "Cancelada por el usuario desde $origen";
        consultar(
            $bd,
            "UPDATE reservas SET estado = 'CANCELADA', motivo_cancelacion = ? WHERE id_reserva = ?",
            [$detalle, $id_reserva]
        );
        anotar_historial($bd, $id_reserva, $estado, 'CANCELADA', $detalle);
    });
}

/** Pago simulado. Si queda APROBADO confirma la reserva y genera el comprobante. */
function registrar_pago(
    PDO $bd,
    int $id_reserva,
    int $id_usuario,
    string $metodo,
    string $estado_pago,
    string $origen
): array {
    if (!in_array($metodo, ['TARJETA', 'TRANSFERENCIA', 'EFECTIVO'], true)
        || !in_array($estado_pago, ['PENDIENTE', 'APROBADO', 'RECHAZADO'], true)) {
        throw new ErrorReserva('Datos de pago inválidos', 400);
    }

    return en_transaccion($bd, function () use ($bd, $id_reserva, $id_usuario, $metodo, $estado_pago, $origen) {
        $reserva = reserva_propia($bd, $id_reserva, $id_usuario);
        if ($reserva['estado'] !== 'PENDIENTE') {
            throw new ErrorReserva('Esta reserva ya no está PENDIENTE de pago', 409);
        }

        $aprobado = $estado_pago === 'APROBADO';
        $nuevo = $aprobado ? 'CONFIRMADA' : 'PENDIENTE';
        consultar(
            $bd,
            'UPDATE reservas SET metodo_pago = ?, estado = ? WHERE id_reserva = ?',
            [$metodo, $nuevo, $id_reserva]
        );

        $referencia = 'TXN-' . date('YmdHis') . '-' . strtoupper(bin2hex(random_bytes(3)));
        consultar(
            $bd,
            'INSERT INTO pagos (id_reserva, monto, pasarela_pago, referencia_transaccion, estado_pago, fecha_pago)
             VALUES (?, ?, ?, ?, ?, ' . ($aprobado ? 'NOW()' : 'NULL') . ')',
            [$id_reserva, $reserva['monto_final'], "$metodo ($origen)", $referencia, $estado_pago]
        );
        $id_pago = (int) $bd->lastInsertId();

        $comprobante = '';
        if ($aprobado) {
            $comprobante = 'COMP-' . date('Y') . '-' . str_pad((string) $id_pago, 6, '0', STR_PAD_LEFT);
            consultar(
                $bd,
                'INSERT INTO comprobantes (id_pago, codigo_comprobante) VALUES (?, ?)',
                [$id_pago, $comprobante]
            );
        }
        anotar_historial($bd, $id_reserva, 'PENDIENTE', $nuevo, "Pago $estado_pago ($metodo) desde $origen");

        return [
            'id_pago' => $id_pago,
            'numero_factura' => $comprobante,
            'estado' => $nuevo,
            'estado_pago' => $estado_pago,
            'metodo_pago' => $metodo,
            'referencia_transaccion' => $referencia,
        ];
    });
}

/** Cambio de estado hecho por un administrador. */
function cambiar_estado_reserva(PDO $bd, int $id_reserva, string $nuevo): void
{
    en_transaccion($bd, function () use ($bd, $id_reserva, $nuevo) {
        $anterior = consultar($bd, 'SELECT estado FROM reservas WHERE id_reserva = ? FOR UPDATE', [$id_reserva])
            ->fetchColumn();
        if ($anterior === false) {
            throw new ErrorReserva('Reserva no encontrada', 404);
        }
        if ($anterior === $nuevo) {
            return;
        }
        consultar($bd, 'UPDATE reservas SET estado = ? WHERE id_reserva = ?', [$nuevo, $id_reserva]);
        anotar_historial($bd, $id_reserva, $anterior, $nuevo, 'Cambio hecho por un administrador desde la web');
    });
}
