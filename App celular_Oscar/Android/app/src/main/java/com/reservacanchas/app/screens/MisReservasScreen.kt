
package com.reservacanchas.app.screens

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.ReservaRepository
import com.reservacanchas.app.models.Reserva
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MisReservasScreen(
    onVolver: () -> Unit,
    idUsuarioActual: Int,
    onPagar: (Reserva) -> Unit
) {
    var reservas by remember {
        mutableStateOf(
            ReservaRepository.obtenerReservasPrueba()
                .filter { it.idUsuario == idUsuarioActual }
        )
    }

    var reservaACancelar by remember {
        mutableStateOf<Reserva?>(null)
    }

    var mensajeCancelacion by remember {
        mutableStateOf("")
    }

    val formatoMoneda = NumberFormat.getCurrencyInstance(
        Locale("es", "CO")
    ).apply {
        maximumFractionDigits = 0
    }

    // CONFIRMACIÓN DE CANCELACIÓN
    if (reservaACancelar != null) {
        AlertDialog(
            onDismissRequest = {
                reservaACancelar = null
            },
            title = {
                Text(
                    "Cancelar reserva",
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
            },
            text = {
                Text(
                    "¿Estás seguro de que deseas cancelar la reserva de " +
                            "${reservaACancelar?.nombreCancha} " +
                            "del ${reservaACancelar?.fechaReserva}?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = reservaACancelar!!.idReserva
                        val resultado = ReservaRepository.cancelarReserva(id)

                        reservas = ReservaRepository.obtenerReservasPrueba()
                            .filter { it.idUsuario == idUsuarioActual }

                        mensajeCancelacion = if (resultado) {
                            "La reserva fue cancelada correctamente."
                        } else {
                            "No fue posible cancelar la reserva."
                        }

                        reservaACancelar = null
                    }
                ) {
                    Text(
                        "Sí, cancelar",
                        color = EstadoOcupado
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        reservaACancelar = null
                    }
                ) {
                    Text(
                        "Volver",
                        color = VerdePrincipal
                    )
                }
            },
            containerColor = Blanco,
            shape = RoundedCornerShape(12.dp)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoGeneral)
    ) {

        // ENCABEZADO INSTITUCIONAL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdePrincipal)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "🏟️ SIRCD",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Mis reservas",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Consulta el estado de tus reservas deportivas.",
                fontSize = 12.sp,
                color = Blanco.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            Text(
                text = "Historial de reservas",
                fontSize = 17.sp,
                color = TextoPrincipal,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (mensajeCancelacion.isNotEmpty()) {
                Text(
                    text = mensajeCancelacion,
                    color = EstadoDisponible,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(8.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = reservas,
                    key = { it.idReserva }
                ) { reserva ->

                    val colorEstado = when (reserva.estado) {
                        "CONFIRMADA" -> EstadoDisponible
                        "PENDIENTE" -> EstadoPendiente
                        "CANCELADA" -> EstadoOcupado
                        "COMPLETADA" -> Color(0xFF1565C0)
                        else -> TextoSecundario
                    }

                    val fondoEstado = when (reserva.estado) {
                        "CONFIRMADA" -> EstadoDisponible.copy(alpha = 0.12f)
                        "PENDIENTE" -> EstadoPendiente.copy(alpha = 0.12f)
                        "CANCELADA" -> EstadoOcupado.copy(alpha = 0.12f)
                        "COMPLETADA" -> Color(0xFF1565C0).copy(alpha = 0.12f)
                        else -> FondoGeneral
                    }

                    val colorPago = when (reserva.estadoPago) {
                        "APROBADO" -> EstadoDisponible
                        "RECHAZADO" -> EstadoOcupado
                        else -> EstadoPendiente
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Blanco
                        ),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            BordeSuave
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Text(
                                text = "🏟️ ${reserva.nombreCancha}",
                                fontSize = 17.sp,
                                color = VerdePrincipal,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "📅 Fecha de reserva",
                                fontSize = 12.sp,
                                color = TextoSecundario
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                reserva.fechaReserva,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextoPrincipal
                            )

                            Spacer(modifier = Modifier.height(9.dp))

                            Text(
                                "🕒 Horario reservado",
                                fontSize = 12.sp,
                                color = TextoSecundario
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                "${reserva.horaInicio} - ${reserva.horaFin}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextoPrincipal
                            )

                            Spacer(modifier = Modifier.height(13.dp))

                            HorizontalDivider(color = BordeSuave)

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Resumen del pago",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = TextoPrincipal
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            FilaValor(
                                "Tarifa base",
                                formatoMoneda.format(reserva.tarifaBase)
                            )

                            FilaValor(
                                "Descuento",
                                formatoMoneda.format(reserva.valorDescuento)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            HorizontalDivider(color = BordeSuave)

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "TOTAL",
                                    fontWeight = FontWeight.Bold,
                                    color = VerdePrincipal
                                )

                                Text(
                                    formatoMoneda.format(reserva.montoFinal),
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdePrincipal
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Estado de la reserva",
                                fontSize = 12.sp,
                                color = TextoSecundario
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = fondoEstado
                            ) {
                                Text(
                                    reserva.estado,
                                    modifier = Modifier.padding(
                                        horizontal = 11.dp,
                                        vertical = 7.dp
                                    ),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = colorEstado
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                "Estado del pago: ${reserva.estadoPago}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colorPago
                            )

                            // PAGAR
                            if (
                                reserva.estadoPago != "APROBADO" &&
                                reserva.estado != "CANCELADA"
                            ) {
                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        onPagar(reserva)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = VerdePrincipal
                                    )
                                ) {
                                    Text(
                                        "💳 Pagar",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            // FACTURA
                            if (reserva.estadoPago == "APROBADO") {
                                Spacer(modifier = Modifier.height(9.dp))

                                Text(
                                    "Factura: ${reserva.numeroFactura}",
                                    color = VerdePrincipal,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // CANCELAR
                            if (
                                reserva.estado != "CANCELADA" &&
                                reserva.estado != "COMPLETADA" &&
                                reserva.estadoPago != "APROBADO"
                            ) {
                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedButton(
                                    onClick = {
                                        reservaACancelar = reserva
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(44.dp),
                                    shape = RoundedCornerShape(6.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = EstadoOcupado
                                    )
                                ) {
                                    Text(
                                        "Cancelar reserva",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                if (reservas.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Blanco
                            ),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                BordeSuave
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(26.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "📋",
                                    fontSize = 36.sp
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Text(
                                    "No tienes reservas registradas.",
                                    color = TextoSecundario,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal
                )
            ) {
                Text(
                    "Volver al inicio",
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
            }
        }
    }
}

@Composable
private fun FilaValor(
    concepto: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            concepto,
            fontSize = 12.sp,
            color = TextoSecundario
        )

        Text(
            valor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextoPrincipal
        )
    }
}
