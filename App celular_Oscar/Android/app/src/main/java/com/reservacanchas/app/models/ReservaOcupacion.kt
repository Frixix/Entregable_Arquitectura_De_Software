
package com.reservacanchas.app.models

data class ReservaOcupacion(
    val idCancha: Int,
    val idHorario: Int,
    val fechaReserva: String,
    val estado: String
)

