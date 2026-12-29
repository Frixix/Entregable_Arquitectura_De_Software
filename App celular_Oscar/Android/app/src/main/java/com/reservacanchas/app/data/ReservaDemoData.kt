
package com.reservacanchas.app.data

import com.reservacanchas.app.models.Reserva

object ReservaDemoData {

    fun obtenerReservasIniciales(): List<Reserva> {
        return listOf(
            Reserva(
                idReserva = 1,
                idUsuario = 2,
                idCancha = 1,
                idHorario = 1,
                nombreCancha = "Cancha Multiple A",
                fechaReserva = "2026-12-12",
                horaInicio = "08:00",
                horaFin = "09:00",
                tarifaBase = 35000.0,
                valorDescuento = 17500.0,
                montoFinal = 17500.0,
                estado = "CONFIRMADA"
            )
        )
    }
}
