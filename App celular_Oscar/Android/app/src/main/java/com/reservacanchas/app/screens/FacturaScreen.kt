package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.models.Reserva
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FacturaScreen(
    reserva: Reserva,
    nombreUsuario: String,
    onVolver: () -> Unit
) {
    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
    }

    val metodo = when (reserva.metodoPago) {
        "TARJETA" -> "💳  Tarjeta de crédito / débito"
        "TRANSFERENCIA" -> "🏦  Transferencia bancaria"
        "EFECTIVO" -> "💵  Efectivo"
        else -> reserva.metodoPago
    }

    val mensajePago = when {
        reserva.estadoPago == "APROBADO" && reserva.metodoPago == "TARJETA" ->
            "Pago aprobado virtualmente."
        reserva.estadoPago == "APROBADO" && reserva.metodoPago == "TRANSFERENCIA" ->
            "Transferencia aprobada en esta simulación."
        reserva.metodoPago == "TRANSFERENCIA" ->
            "Realiza la transferencia a la cuenta ficticia: 000-1234-5678"
        reserva.metodoPago == "EFECTIVO" ->
            "Debes acercarte a la ventanilla autorizada para realizar el pago."
        else -> "Pago pendiente de confirmación."
    }

    val pagoAprobado = reserva.estadoPago == "APROBADO"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
    ) {
        // ENCABEZADO OSCURO (estilo Sidebar de la versión web)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdeSidebar)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeOscuro),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🧾", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Comprobante de pago",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Información de tu reserva deportiva",
                    fontSize = 12.sp,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // TARJETA DEL COMPROBANTE
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {
                    Text(
                        text = "FACTURA SIMULADA SIRCD",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = GrisCaja
                        ) {
                            Text(
                                text = "N.º ${reserva.numeroFactura}",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = VerdeOscuro,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Borde)
                    Spacer(modifier = Modifier.height(14.dp))

                    SeccionFactura("DATOS DEL USUARIO")
                    Spacer(modifier = Modifier.height(6.dp))
                    DatoFactura("Usuario", nombreUsuario)

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Borde)
                    Spacer(modifier = Modifier.height(14.dp))

                    SeccionFactura("DATOS DE LA RESERVA")
                    Spacer(modifier = Modifier.height(6.dp))
                    DatoFactura("Cancha", reserva.nombreCancha)
                    DatoFactura("Fecha", reserva.fechaReserva)
                    DatoFactura("Horario", "${reserva.horaInicio} - ${reserva.horaFin}")

                    Spacer(modifier = Modifier.height(14.dp))
                    HorizontalDivider(color = Borde)
                    Spacer(modifier = Modifier.height(14.dp))

                    SeccionFactura("INFORMACIÓN DEL PAGO")
                    Spacer(modifier = Modifier.height(6.dp))
                    DatoFactura("Método", metodo)

                    Spacer(modifier = Modifier.height(14.dp))

                    // CAJA DEL TOTAL (estilo .tarifas-box de la web)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GrisCaja)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = if (pagoAprobado) "TOTAL PAGADO" else "TOTAL POR PAGAR",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoSecundario
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = formatoMoneda.format(reserva.montoFinal),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeOscuro
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = mensajePago,
                        fontSize = 12.5.sp,
                        color = TextoSecundario,
                        lineHeight = 18.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // ESTADO DE CONFIRMACIÓN (estilo .alerta / .pill-estado de la web)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (pagoAprobado) VerdeSuave else PendienteFondo)
                            .padding(vertical = 12.dp, horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (pagoAprobado) {
                                "✓ RESERVA CONFIRMADA"
                            } else {
                                "PAGO PENDIENTE DE CONFIRMACIÓN"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (pagoAprobado) VerdeTexto else PendienteTexto,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN VOLVER
            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeOscuro,
                    contentColor = Blanco
                )
            ) {
                Text(
                    text = "Volver a mis reservas",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            }
        }
    }
}

@Composable
private fun SeccionFactura(titulo: String) {
    Text(
        text = titulo,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = TextoSecundario,
        letterSpacing = 0.5.sp
    )
}

@Composable
private fun DatoFactura(
    etiqueta: String,
    valor: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = etiqueta,
            fontSize = 12.5.sp,
            color = TextoSecundario
        )
        Text(
            text = valor,
            fontSize = 13.5.sp,
            color = TextoPrincipal,
            fontWeight = FontWeight.SemiBold
        )
    }
}