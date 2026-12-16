


package com.reservacanchas.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.CanchaRepository
import com.reservacanchas.app.data.HorarioRepository
import com.reservacanchas.app.data.ReservaRepository
import com.reservacanchas.app.data.DisponibilidadRepository
import com.reservacanchas.app.models.Reserva
import java.text.NumberFormat
import java.util.Locale

private val VerdeReserva = Color(0xFF2C5F2D)
private val FondoReserva = Color(0xFFF4F6F8)

@Composable
fun CrearReservaScreen(
    idCancha: Int,
    idHorario: Int,
    fecha: String,
    idUsuario: Int,
    onVolver: () -> Unit,
    onConfirmar: () -> Unit
) {

    val cancha = CanchaRepository.obtenerCanchasPrueba()
        .find { it.idCancha == idCancha }

    val horario = HorarioRepository.obtenerHorariosPrueba()
        .find { it.idHorario == idHorario }

    val formatoMoneda = NumberFormat.getNumberInstance(
        Locale("es", "CO")
    )

    val tarifa = cancha?.tarifa ?: 0.0
    val descuento = 0.0
    val total = tarifa - descuento

    var mensajeError by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoReserva)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        // ENCABEZADO

        Text(
            text = "Confirmar reserva",
            fontSize = 25.sp,
            fontWeight = FontWeight.Bold,
            color = VerdeReserva
        )

        Text(
            text = "Revisa los datos antes de continuar.",
            fontSize = 13.sp,
            color = Color.Gray
        )

        // RESUMEN DE LA RESERVA

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {

            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {

                Text(
                    text = "🏟️ Resumen de la reserva",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeReserva
                )

                HorizontalDivider(
                    color = Color(0xFFE0E0E0)
                )

                FilaReserva(
                    titulo = "Cancha",
                    valor = cancha?.nombre ?: "No encontrada"
                )

                FilaReserva(
                    titulo = "Deporte",
                    valor = cancha?.deporte ?: "No disponible"
                )

                FilaReserva(
                    titulo = "Fecha",
                    valor = fecha
                )

                FilaReserva(
                    titulo = "Horario",
                    valor = if (horario != null) {
                        "${horario.horaInicio} - ${horario.horaFin}"
                    } else {
                        "No encontrado"
                    }
                )

                HorizontalDivider(
                    color = Color(0xFFE0E0E0)
                )

                Text(
                    text = "Resumen económico",
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333)
                )

                FilaReserva(
                    titulo = "Tarifa base",
                    valor = "$${formatoMoneda.format(tarifa)}"
                )

                FilaReserva(
                    titulo = "Descuento",
                    valor = "$${formatoMoneda.format(descuento)}"
                )

                HorizontalDivider(
                    color = Color(0xFFE0E0E0)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {

                    Text(
                        text = "TOTAL",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeReserva
                    )

                    Text(
                        text = "$${formatoMoneda.format(total)}",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdeReserva
                    )
                }
            }
        }

        // MENSAJE DE ERROR

        if (mensajeError.isNotEmpty()) {

            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFFFFEBEE),
                shape = RoundedCornerShape(9.dp)
            ) {
                Text(
                    text = mensajeError,
                    modifier = Modifier.padding(12.dp),
                    color = Color(0xFFC62828),
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // CONFIRMAR RESERVA

        Button(
            onClick = {

                if (cancha == null || horario == null) {

                    mensajeError =
                        "No se encontraron los datos de la reserva."

                } else if (cancha.estado != "DISPONIBLE") {

                    mensajeError =
                        "Esta cancha no está disponible."

                } else if (
                    DisponibilidadRepository.estaOcupado(
                        idCancha,
                        idHorario,
                        fecha
                    )
                ) {

                    mensajeError =
                        "Este horario ya está ocupado. Selecciona otro."

                } else {

                    val nuevaReserva = Reserva(
                        idReserva = 0,
                        idUsuario = idUsuario,
                        idCancha = idCancha,
                        idHorario = idHorario,
                        nombreCancha = cancha.nombre,
                        fechaReserva = fecha,
                        horaInicio = horario.horaInicio,
                        horaFin = horario.horaFin,
                        tarifaBase = tarifa,
                        valorDescuento = descuento,
                        montoFinal = total,
                        estado = "CONFIRMADA"
                    )

                    val registrada =
                        ReservaRepository.registrarReserva(nuevaReserva)

                    if (registrada) {
                        mensajeError = ""
                        onConfirmar()
                    } else {
                        mensajeError =
                            "No fue posible registrar la reserva. El horario puede estar ocupado."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            enabled = cancha != null &&
                    horario != null &&
                    cancha.estado == "DISPONIBLE",
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VerdeReserva
            )
        ) {
            Text(
                text = "✓  Confirmar reserva",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(9.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = VerdeReserva
            )
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun FilaReserva(
    titulo: String,
    valor: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = titulo,
            color = Color.Gray,
            fontSize = 13.sp
        )

        Text(
            text = valor,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = Color(0xFF333333)
        )
    }
}
