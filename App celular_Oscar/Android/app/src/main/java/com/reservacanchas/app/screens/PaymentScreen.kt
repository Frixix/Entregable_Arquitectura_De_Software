
package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.ReservaRepository
import com.reservacanchas.app.models.Reserva
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PaymentScreen(
    reserva: Reserva,
    onPagoFinalizado: (Reserva) -> Unit,
    onVolver: () -> Unit
) {
    var metodoPago by remember {
        mutableStateOf("TARJETA")
    }

    var mensaje by remember {
        mutableStateOf("")
    }

    val formatoMoneda = NumberFormat.getCurrencyInstance(
        Locale("es", "CO")
    ).apply {
        maximumFractionDigits = 0
    }

    val metodos = listOf(
        "TARJETA" to "💳 Tarjeta de crédito o débito",
        "TRANSFERENCIA" to "🏦 Transferencia bancaria",
        "EFECTIVO" to "💵 Pago en efectivo"
    )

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
                text = "Pasarela de pagos",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Sistema de pagos simulado SIRCD",
                fontSize = 12.sp,
                color = Blanco.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            // RESUMEN DE LA RESERVA
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Blanco
                ),
                border = BorderStroke(1.dp, BordeSuave),
                elevation = CardDefaults.cardElevation(2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "🏟️ Resumen de la reserva",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePrincipal
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DatoPago("Cancha", reserva.nombreCancha)
                    DatoPago("Fecha", reserva.fechaReserva)
                    DatoPago(
                        "Horario",
                        "${reserva.horaInicio} - ${reserva.horaFin}"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(color = BordeSuave)

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        color = FondoGeneral
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = "TOTAL A PAGAR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoSecundario
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = formatoMoneda.format(reserva.montoFinal),
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdePrincipal
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Selecciona el método de pago",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(10.dp))

            // MÉTODOS DE PAGO
            metodos.forEach { (valor, texto) ->

                val seleccionado = metodoPago == valor

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (seleccionado) {
                            EstadoDisponible.copy(alpha = 0.10f)
                        } else {
                            Blanco
                        }
                    ),
                    border = BorderStroke(
                        1.dp,
                        if (seleccionado) VerdePrincipal else BordeSuave
                    ),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = seleccionado,
                            onClick = {
                                metodoPago = valor
                                mensaje = ""
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = VerdePrincipal
                            )
                        )

                        Text(
                            text = texto,
                            fontSize = 13.sp,
                            fontWeight = if (seleccionado) {
                                FontWeight.SemiBold
                            } else {
                                FontWeight.Normal
                            },
                            color = TextoPrincipal,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // INFORMACIÓN DE TRANSFERENCIA
            if (metodoPago == "TRANSFERENCIA") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = EstadoDisponible.copy(alpha = 0.10f)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Text(
                            text = "Datos de transferencia",
                            fontWeight = FontWeight.Bold,
                            color = VerdePrincipal
                        )

                        Spacer(modifier = Modifier.height(5.dp))

                        Text(
                            text = "Cuenta de prueba: 000-1234-5678",
                            fontSize = 13.sp,
                            color = TextoPrincipal
                        )
                    }
                }
            }

            // INFORMACIÓN DE EFECTIVO
            if (metodoPago == "EFECTIVO") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    color = EstadoPendiente.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = "El pago deberá realizarse en la ventanilla autorizada.",
                        modifier = Modifier.padding(14.dp),
                        color = TextoPrincipal,
                        fontSize = 13.sp
                    )
                }
            }

            if (mensaje.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = mensaje,
                    color = EstadoOcupado,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // PROCESAR PAGO
            Button(
                onClick = {
                    val resultado = ReservaRepository.registrarPago(
                        idReserva = reserva.idReserva,
                        metodoPago = metodoPago,
                        estadoPago = if (metodoPago == "EFECTIVO") {
                            "PENDIENTE"
                        } else {
                            "APROBADO"
                        }
                    )

                    if (resultado != null) {
                        onPagoFinalizado(resultado)
                    } else {
                        mensaje = "No fue posible registrar el pago."
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal
                )
            ) {
                Text(
                    text = "Procesar pago",
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
            }

            Spacer(modifier = Modifier.height(9.dp))

            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, VerdePrincipal),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = VerdePrincipal
                )
            ) {
                Text("Volver a mis reservas")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Los pagos de esta versión son simulados.",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.sp,
                color = TextoSecundario,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DatoPago(
    etiqueta: String,
    valor: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp)
    ) {
        Text(
            text = etiqueta,
            fontSize = 11.sp,
            color = TextoSecundario
        )

        Text(
            text = valor,
            fontSize = 14.sp,
            color = TextoPrincipal,
            fontWeight = FontWeight.Medium
        )
    }
}
