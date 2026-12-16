
package com.reservacanchas.app.data

import androidx.compose.runtime.mutableStateListOf
import com.reservacanchas.app.models.Reserva

object ReservaRepository {

    private val reservas = mutableStateListOf<Reserva>().apply {
        addAll(ReservaDemoData.obtenerReservasIniciales())
    }

    private var siguienteNumeroFactura = 1

    fun obtenerReservasPrueba(): List<Reserva> {
        return reservas.toList()
    }

    fun registrarReserva(nuevaReserva: Reserva): Boolean {

        val horarioOcupado = reservas.any { reserva ->
            reserva.idCancha == nuevaReserva.idCancha &&
                    reserva.idHorario == nuevaReserva.idHorario &&
                    reserva.fechaReserva == nuevaReserva.fechaReserva &&
                    reserva.estado != "CANCELADA"
        }

        if (horarioOcupado) return false

        val nuevoId = (reservas.maxOfOrNull {
            it.idReserva
        } ?: 0) + 1

        reservas.add(nuevaReserva.copy(idReserva = nuevoId))

        return true
    }

    fun registrarPago(
        idReserva: Int,
        metodoPago: String,
        estadoPago: String
    ): Reserva? {

        val metodosPermitidos = listOf(
            "TARJETA",
            "TRANSFERENCIA",
            "EFECTIVO"
        )

        val estadosPermitidos = listOf(
            "PENDIENTE",
            "APROBADO",
            "RECHAZADO"
        )

        if (
            metodoPago !in metodosPermitidos ||
            estadoPago !in estadosPermitidos
        ) return null

        val indice = reservas.indexOfFirst {
            it.idReserva == idReserva
        }

        if (indice == -1) return null

        val reserva = reservas[indice]

        if (
            reserva.estado == "CANCELADA" ||
            reserva.estadoPago == "APROBADO"
        ) return null

        val numeroFactura = if (estadoPago == "APROBADO") {
            "SIRCD-${siguienteNumeroFactura.toString().padStart(6, '0')}"
        } else {
            ""
        }

        if (estadoPago == "APROBADO") {
            siguienteNumeroFactura++
        }

        val reservaActualizada = reserva.copy(
            estadoPago = estadoPago,
            metodoPago = metodoPago,
            numeroFactura = numeroFactura
        )

        reservas[indice] = reservaActualizada

        return reservaActualizada
    }

    fun cancelarReserva(idReserva: Int): Boolean {

        val indice = reservas.indexOfFirst {
            it.idReserva == idReserva
        }

        if (indice == -1) return false

        val reserva = reservas[indice]

        if (
            reserva.estado == "CANCELADA" ||
            reserva.estado == "COMPLETADA" ||
            reserva.estadoPago == "APROBADO"
        ) return false

        reservas[indice] = reserva.copy(
            estado = "CANCELADA"
        )

        return true
    }
}
