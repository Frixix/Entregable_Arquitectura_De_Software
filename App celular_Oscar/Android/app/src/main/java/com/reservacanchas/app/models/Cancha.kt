
package com.reservacanchas.app.models

data class Cancha(
    val idCancha: Int,
    val nombre: String,
    val deporte: String,
    val tarifa: Double,
    val estado: String,
    val restricciones: String,
    val tarifaInstitucional: Double = tarifa
)
