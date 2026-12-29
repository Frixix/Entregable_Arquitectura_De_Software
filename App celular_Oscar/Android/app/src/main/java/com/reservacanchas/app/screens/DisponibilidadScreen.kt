




package com.reservacanchas.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.CanchaRepository
import com.reservacanchas.app.data.HorarioRepository
import com.reservacanchas.app.data.DisponibilidadRepository
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

private val VerdeSIRCD = Color(0xFF2C5F2D)
private val FondoSIRCD = Color(0xFFF4F6F8)
private val AzulSIRCD = Color(0xFF183B56)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisponibilidadScreen(
    onVolver: () -> Unit,
    onContinuar: (Int, Int, String) -> Unit
) {
    val canchas = CanchaRepository.obtenerCanchasPrueba()
    val horarios = HorarioRepository.obtenerHorariosPrueba()

    var canchaSeleccionadaId by remember {
        mutableIntStateOf(1)
    }

    var horarioSeleccionadoId by remember {
        mutableIntStateOf(0)
    }

    var mensajeSeleccion by remember {
        mutableStateOf("")
    }

    var menuAbierto by remember {
        mutableStateOf(false)
    }

    var mostrarCalendario by remember {
        mutableStateOf(false)
    }
    var fechaSeleccionada by remember {
        mutableStateOf(
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.format(Calendar.getInstance(TimeZone.getTimeZone("UTC")).time)
        )
    }

    val formatoFecha = remember {
        SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    val formatoMoneda = remember {
        NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
            maximumFractionDigits = 0
        }
    }

    val fechaMostrar = try {
        val fecha = formatoFecha.parse(fechaSeleccionada)
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(fecha!!)
    } catch (e: Exception) {
        fechaSeleccionada
    }

    val canchaSeleccionada = canchas.find {
        it.idCancha == canchaSeleccionadaId
    }

    val horariosCancha = horarios.filter {
        it.idCancha == canchaSeleccionadaId && it.activo
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoSIRCD)
    ) {

        // ENCABEZADO INSTITUCIONAL

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdeSIRCD)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "🏟️ SIRCD",
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Consultar disponibilidad",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Encuentra el horario ideal para tu deporte.",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {

            // SELECTOR DE CANCHA

            Text(
                text = "Selecciona una cancha",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AzulSIRCD
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box {
                OutlinedButton(
                    onClick = { menuAbierto = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VerdeSIRCD
                    )
                ) {
                    Text(
                        text = canchaSeleccionada?.nombre
                            ?: "Seleccionar cancha"
                    )
                }

                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false }
                ) {
                    canchas.forEach { cancha ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(cancha.nombre)
                                    Text(
                                        text = cancha.estado,
                                        fontSize = 11.sp,
                                        color = if (cancha.estado == "DISPONIBLE") {
                                            Color(0xFF168447)
                                        } else {
                                            Color(0xFFC62828)
                                        }
                                    )
                                }
                            },
                            onClick = {
                                canchaSeleccionadaId = cancha.idCancha
                                horarioSeleccionadoId = 0
                                mensajeSeleccion = ""
                                menuAbierto = false
                            },
                            enabled = cancha.estado == "DISPONIBLE"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // INFORMACIÓN DE LA CANCHA

            canchaSeleccionada?.let { cancha ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    ),
                    elevation = CardDefaults.cardElevation(3.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "🏟️ ${cancha.nombre}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeSIRCD
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Deporte: ${cancha.deporte}",
                            fontSize = 13.sp,
                            color = Color.DarkGray
                        )

                        Spacer(modifier = Modifier.height(7.dp))

                        Text(
                            text = "Tarifa por hora: ${
                                formatoMoneda.format(cancha.tarifa)
                            }",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = VerdeSIRCD
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        HorizontalDivider(color = Color(0xFFE0E0E0))

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "Restricciones",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = AzulSIRCD
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = cancha.restricciones,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )

                        if (cancha.estado != "DISPONIBLE") {
                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "CANCHA EN MANTENIMIENTO",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // FECHA

            Text(
                text = "Selecciona una fecha",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = AzulSIRCD
            )

            Spacer(modifier = Modifier.height(6.dp))

            OutlinedButton(
                onClick = { mostrarCalendario = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = VerdeSIRCD
                )
            ) {
                Text("📅  $fechaMostrar")
            }

            if (mostrarCalendario) {
                val calendario = Calendar.getInstance(
                    TimeZone.getTimeZone("UTC")
                )

                try {
                    calendario.time = formatoFecha.parse(fechaSeleccionada)!!
                } catch (e: Exception) {
                    // Mantiene la fecha actual seleccionada.
                }

                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = calendario.timeInMillis
                )

                DatePickerDialog(
                    onDismissRequest = {
                        mostrarCalendario = false
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let {
                                    val seleccionada = Calendar.getInstance(
                                        TimeZone.getTimeZone("UTC")
                                    )
                                    seleccionada.timeInMillis = it

                                    fechaSeleccionada = formatoFecha.format(
                                        seleccionada.time
                                    )

                                    horarioSeleccionadoId = 0
                                    mensajeSeleccion = ""
                                }

                                mostrarCalendario = false
                            }
                        ) {
                            Text("Aceptar", color = VerdeSIRCD)
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { mostrarCalendario = false }
                        ) {
                            Text("Cancelar", color = VerdeSIRCD)
                        }
                    }
                ) {
                    DatePicker(
                        state = datePickerState,
                        colors = DatePickerDefaults.colors(
                            selectedDayContainerColor = VerdeSIRCD,
                            todayDateBorderColor = VerdeSIRCD
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // HORARIOS

            Text(
                text = "Horarios disponibles",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = AzulSIRCD
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                items(
                    items = horariosCancha,
                    key = { it.idHorario }
                ) { horario ->

                    val ocupado = DisponibilidadRepository.estaOcupado(
                        canchaSeleccionadaId,
                        horario.idHorario,
                        fechaSeleccionada
                    )

                    val seleccionado =
                        horarioSeleccionadoId == horario.idHorario

                    val colorFondo = when {
                        ocupado -> Color(0xFFFFEBEE)
                        seleccionado -> Color(0xFFE8F5E9)
                        else -> Color.White
                    }

                    val colorEstado = when {
                        ocupado -> Color(0xFFC62828)
                        seleccionado -> VerdeSIRCD
                        else -> Color(0xFF168447)
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (!ocupado) {
                                horarioSeleccionadoId = horario.idHorario
                                mensajeSeleccion = ""
                            }
                        },
                        enabled = !ocupado,
                        shape = RoundedCornerShape(11.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = colorFondo
                        ),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🕒 ${horario.horaInicio} - ${horario.horaFin}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color(0xFF333333)
                            )

                            Text(
                                text = when {
                                    ocupado -> "OCUPADO"
                                    seleccionado -> "SELECCIONADO"
                                    else -> "DISPONIBLE"
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = colorEstado
                            )
                        }
                    }
                }

                if (horariosCancha.isEmpty()) {
                    item {
                        Text(
                            text = "No hay horarios registrados para esta cancha.",
                            color = Color.Gray,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // VALIDACIÓN

            if (mensajeSeleccion.isNotEmpty()) {
                Text(
                    text = mensajeSeleccion,
                    color = Color(0xFFC62828),
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }

            // BOTÓN CONTINUAR

            Button(
                onClick = {
                    if (canchaSeleccionada?.estado != "DISPONIBLE") {
                        mensajeSeleccion = "Esta cancha no está disponible para reservas."
                    } else if (horarioSeleccionadoId == 0) {
                        mensajeSeleccion = "Selecciona un horario disponible."
                    } else {
                        onContinuar(
                            canchaSeleccionadaId,
                            horarioSeleccionadoId,
                            fechaSeleccionada
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeSIRCD
                )
            ) {
                Text(
                    "Continuar con la reserva",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(7.dp))

            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(9.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = VerdeSIRCD
                )
            ) {
                Text("Volver al inicio")
            }
        }
    }
}
