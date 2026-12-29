package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
    var metodoPago by remember { mutableStateOf("TARJETA") }
    var mensaje by remember { mutableStateOf("") }

    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
    }

    val metodos = listOf(
        "TARJETA" to "💳  Tarjeta de crédito o débito",
        "TRANSFERENCIA" to "🏦  Transferencia bancaria",
        "EFECTIVO" to "💵  Pago en efectivo"
    )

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
                Text(text = "💳", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Pasarela de pagos",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Sistema de pagos simulado SIRCD",
                    fontSize = 12.sp,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            // RESUMEN DE LA RESERVA
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Resumen de la reserva",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DatoPago("Cancha", reserva.nombreCancha)
                    DatoPago("Fecha", reserva.fechaReserva)
                    DatoPago("Horario", "${reserva.horaInicio} - ${reserva.horaFin}")

                    Spacer(modifier = Modifier.height(12.dp))

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GrisCaja)
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Text(
                            text = "TOTAL A PAGAR",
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
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Selecciona el método de pago",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(8.dp))

            // MÉTODOS DE PAGO
            metodos.forEach { (valor, texto) ->
                val seleccionado = metodoPago == valor

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable {
                            metodoPago = valor
                            mensaje = ""
                        },
                    shape = RoundedCornerShape(12.dp),
                    color = if (seleccionado) VerdeSuave else Blanco,
                    border = BorderStroke(
                        width = if (seleccionado) 1.5.dp else 1.dp,
                        color = if (seleccionado) VerdeOscuro else Borde
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = seleccionado,
                            onClick = {
                                metodoPago = valor
                                mensaje = ""
                            },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = VerdeOscuro,
                                unselectedColor = TextoSecundario
                            )
                        )

                        Text(
                            text = texto,
                            fontSize = 13.5.sp,
                            fontWeight = if (seleccionado) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (seleccionado) VerdeOscuro else TextoPrincipal,
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 6.dp)
                        )
                    }
                }
            }

            // INFORMACIÓN DE TRANSFERENCIA
            if (metodoPago == "TRANSFERENCIA") {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(VerdeSuave)
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = "Datos de transferencia",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = VerdeTexto
                        )
                        Spacer(modifier = Modifier.height(4.dp))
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
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(PendienteFondo)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "El pago deberá realizarse en la ventanilla autorizada.",
                        color = PendienteTexto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (mensaje.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RojoSuave)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = mensaje,
                        color = Rojo,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // BOTÓN PROCESAR PAGO
            Button(
                onClick = {
                    val resultado = ReservaRepository.registrarPago(
                        idReserva = reserva.idReserva,
                        metodoPago = metodoPago,
                        estadoPago = if (metodoPago == "EFECTIVO") "PENDIENTE" else "APROBADO"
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
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeOscuro,
                    contentColor = Blanco
                )
            ) {
                Text(
                    text = "Procesar pago",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // BOTÓN VOLVER
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp),
                shape = RoundedCornerShape(10.dp),
                color = GrisCaja,
                border = BorderStroke(1.dp, Borde),
                onClick = onVolver
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Volver a mis reservas",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Los pagos de esta versión son simulados.",
                modifier = Modifier.fillMaxWidth(),
                fontSize = 11.5.sp,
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