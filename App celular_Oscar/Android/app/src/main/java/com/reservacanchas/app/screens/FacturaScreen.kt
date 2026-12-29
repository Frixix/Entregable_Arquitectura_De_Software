
package com.reservacanchas.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.models.Reserva
import java.text.NumberFormat
import java.util.Locale

private val VerdeFactura = Color(0xFF2C5F2D)
private val FondoFactura = Color(0xFFF4F6F8)
private val GrisFactura = Color(0xFF666666)

@Composable
fun FacturaScreen(
    reserva: Reserva,
    nombreUsuario: String,
    onVolver: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(
        Locale("es", "CO")
    ).apply {
        maximumFractionDigits = 0
    }

    val metodo = when (reserva.metodoPago) {
        "TARJETA" -> "💳 Tarjeta de Crédito / Débito"
        "TRANSFERENCIA" -> "🏦 Transferencia Bancaria"
        "EFECTIVO" -> "💵 Efectivo"
        else -> reserva.metodoPago
    }

    val mensajePago = when {
        reserva.estadoPago == "APROBADO" &&
                reserva.metodoPago == "TARJETA" ->
            "Pago aprobado virtualmente."

        reserva.estadoPago == "APROBADO" &&
                reserva.metodoPago == "TRANSFERENCIA" ->
            "Transferencia aprobada en esta simulación."

        reserva.metodoPago == "TRANSFERENCIA" ->
            "Realiza la transferencia al número ficticio: 000-1234-5678"

        reserva.metodoPago == "EFECTIVO" ->
            "Debes acercarte a la ventanilla autorizada para realizar el pago."

        else -> "Pago pendiente de confirmación."
    }

    val pagoAprobado = reserva.estadoPago == "APROBADO"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoFactura)
    ) {

        // ENCABEZADO INSTITUCIONAL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdeFactura)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "🏟️ SIRCD",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Comprobante de pago",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Información de tu reserva deportiva",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        // CONTENIDO DE LA FACTURA Y BOTÓN
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            // TARJETA DESPLAZABLE
            Card(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {

                    Text(
                        text = "🧾 FACTURA SIMULADA SIRCD",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeFactura,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Factura N.º ${reserva.numeroFactura}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeFactura
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "DATOS DEL USUARIO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrisFactura
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DatoFactura("Usuario", nombreUsuario)

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "DATOS DE LA RESERVA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrisFactura
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    DatoFactura("Cancha", reserva.nombreCancha)
                    DatoFactura("Fecha", reserva.fechaReserva)
                    DatoFactura(
                        "Horario",
                        "${reserva.horaInicio} - ${reserva.horaFin}"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    HorizontalDivider(color = Color(0xFFE0E0E0))

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "INFORMACIÓN DEL PAGO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = GrisFactura
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DatoFactura("Método", metodo)

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFF4F6F8)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp)
                        ) {
                            Text(
                                text = if (pagoAprobado) {
                                    "TOTAL PAGADO"
                                } else {
                                    "TOTAL POR PAGAR"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = GrisFactura
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = formatoMoneda.format(reserva.montoFinal),
                                fontSize = 25.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdeFactura
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = mensajePago,
                        fontSize = 12.sp,
                        color = GrisFactura
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        color = if (pagoAprobado) {
                            Color(0xFFE8F5E9)
                        } else {
                            Color(0xFFFFF8E1)
                        }
                    ) {
                        Text(
                            text = if (pagoAprobado) {
                                "✓ RESERVA CONFIRMADA"
                            } else {
                                "PAGO PENDIENTE DE CONFIRMACIÓN"
                            },
                            modifier = Modifier.padding(12.dp),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pagoAprobado) {
                                Color(0xFF168447)
                            } else {
                                Color(0xFFE69B00)
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN SIEMPRE VISIBLE
            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeFactura
                )
            ) {
                Text(
                    text = "Volver a mis reservas",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DatoFactura(
    etiqueta: String,
    valor: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = etiqueta,
            fontSize = 11.sp,
            color = GrisFactura,
            fontWeight = FontWeight.Medium
        )

        Text(
            text = valor,
            fontSize = 14.sp,
            color = Color(0xFF333333),
            fontWeight = FontWeight.Medium
        )
    }
}
