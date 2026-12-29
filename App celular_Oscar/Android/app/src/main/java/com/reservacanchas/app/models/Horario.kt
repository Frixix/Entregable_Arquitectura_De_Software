
package com.reservacanchas.app.models

data class Horario(
    val idHorario: Int,
    val idCancha: Int,
    val horaInicio: String,
    val horaFin: String,
    val activo: Boolean
)
