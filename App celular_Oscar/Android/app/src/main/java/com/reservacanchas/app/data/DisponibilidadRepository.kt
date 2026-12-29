
package com.reservacanchas.app.data

import com.reservacanchas.app.models.ReservaOcupacion

object DisponibilidadRepository {

    fun obtenerReservasPrueba(): List<ReservaOcupacion> {

        return ReservaRepository.obtenerReservasPrueba().map { reserva ->
            ReservaOcupacion(
                idCancha = reserva.idCancha,
                idHorario = reserva.idHorario,
                fechaReserva = reserva.fechaReserva,
                estado = reserva.estado
            )
        }
    }

    fun estaOcupado(
        idCancha: Int,
        idHorario: Int,
        fecha: String
    ): Boolean {

        return obtenerReservasPrueba().any { reserva ->
            reserva.idCancha == idCancha &&
                    reserva.idHorario == idHorario &&
                    reserva.fechaReserva == fecha &&
                    reserva.estado != "CANCELADA"
        }
    }
}
