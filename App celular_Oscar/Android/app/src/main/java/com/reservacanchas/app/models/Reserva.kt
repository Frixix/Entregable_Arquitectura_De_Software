

package com.reservacanchas.app.models

data class Reserva(
    val idReserva: Int,
    val idUsuario: Int,
    val idCancha: Int,
    val idHorario: Int,
    val nombreCancha: String,
    val fechaReserva: String,
    val horaInicio: String,
    val horaFin: String,
    val tarifaBase: Double,
    val valorDescuento: Double,
    val montoFinal: Double,
    val estado: String,
    val estadoPago: String = "PENDIENTE",
    val metodoPago: String = "",
    val numeroFactura: String = ""
)

