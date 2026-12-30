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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.CanchaRepository
import com.reservacanchas.app.data.DisponibilidadRepository
import com.reservacanchas.app.data.HorarioRepository
import com.reservacanchas.app.data.ReservaRepository
import com.reservacanchas.app.models.Reserva
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CrearReservaScreen(
    idCancha: Int,
    idHorario: Int,
    fecha: String,
    idUsuario: Int,
    onVolver: () -> Unit,
    onConfirmar: () -> Unit
) {
    val cancha = remember {
        CanchaRepository.obtenerCanchasPrueba().find { it.idCancha == idCancha }
    }

    val horario = remember {
        HorarioRepository.obtenerHorariosPrueba().find { it.idHorario == idHorario }
    }

    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
    }

    val tarifa = horario?.tarifaBase ?: 0.0
    val descuento = horario?.valorDescuento ?: 0.0
    val total = horario?.montoFinal ?: 0.0

    var mensajeError by remember { mutableStateOf("") }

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
                Text(text = "✅", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Confirmar reserva",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Revisa los datos antes de continuar",
                    fontSize = 12.sp,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // RESUMEN DE LA RESERVA
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Blanco,
                    border = BorderStroke(1.dp, Borde),
                    shadowElevation = 1.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Resumen de la reserva",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoPrincipal
                        )

                        HorizontalDivider(color = Borde)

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

                        // CAJA ECONÓMICA (estilo .tarifas-box de la web)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(GrisCaja)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Resumen económico",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextoPrincipal
                            )

                            FilaReserva(
                                titulo = "Tarifa base",
                                valor = formatoMoneda.format(tarifa)
                            )
                            FilaReserva(
                                titulo = "Descuento",
                                valor = formatoMoneda.format(descuento)
                            )

                            HorizontalDivider(
                                color = Borde,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "TOTAL",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal
                                )
                                Text(
                                    text = formatoMoneda.format(total),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = VerdeOscuro
                                )
                            }
                        }
                    }
                }

                // ALERTA DE ERROR (estilo .alerta.error de la web)
                if (mensajeError.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(RojoSuave)
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = mensajeError,
                            color = Rojo,
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN CONFIRMAR RESERVA
            Button(
                onClick = {
                    if (cancha == null || horario == null) {
                        mensajeError = "No se encontraron los datos de la reserva."
                    } else if (cancha.estado != "DISPONIBLE") {
                        mensajeError = "Esta cancha no está disponible."
                    } else if (
                        DisponibilidadRepository.estaOcupado(idCancha, idHorario, fecha)
                    ) {
                        mensajeError = "Este horario ya está ocupado. Selecciona otro."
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

                        val registrada = ReservaRepository.registrarReserva(nuevaReserva)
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
                    .height(50.dp),
                enabled = cancha != null && horario != null && cancha.estado == "DISPONIBLE",
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeOscuro,
                    contentColor = Blanco,
                    disabledContainerColor = DeshabilitadoFondo,
                    disabledContentColor = DeshabilitadoTexto
                )
            ) {
                Text(
                    text = "Confirmar reserva",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // BOTÓN VOLVER (estilo .btn-modal-secundario de la web)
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
                        text = "Volver",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                }
            }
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
            color = TextoSecundario,
            fontSize = 13.sp
        )
        Text(
            text = valor,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = TextoPrincipal
        )
    }
}