
package com.reservacanchas.app.models

data class Horario(
    val idHorario: Int,
    val idCancha: Int,
    val horaInicio: String,
    val horaFin: String,
    val activo: Boolean,
    // Precio para el usuario que inició sesión, calculado por el servidor
    val tarifaBase: Double = 0.0,
    val valorDescuento: Double = 0.0,
    val montoFinal: Double = 0.0
)
