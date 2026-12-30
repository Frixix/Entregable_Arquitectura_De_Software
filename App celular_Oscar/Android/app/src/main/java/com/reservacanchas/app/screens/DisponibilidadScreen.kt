package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisponibilidadScreen(
    onVolver: () -> Unit,
    onContinuar: (Int, Int, String) -> Unit
) {
    val canchas = remember { CanchaRepository.obtenerCanchasPrueba() }
    val horarios = remember { HorarioRepository.obtenerHorariosPrueba() }

    var canchaSeleccionadaId by remember { mutableIntStateOf(1) }
    var horarioSeleccionadoId by remember { mutableIntStateOf(0) }
    var mensajeSeleccion by remember { mutableStateOf("") }
    var menuAbierto by remember { mutableStateOf(false) }
    var mostrarCalendario by remember { mutableStateOf(false) }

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

    val canchaSeleccionada = canchas.find { it.idCancha == canchaSeleccionadaId }
    val horariosCancha = horarios.filter { it.idCancha == canchaSeleccionadaId && it.activo }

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
                Text(text = "📅", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Consultar disponibilidad",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Encuentra el horario ideal para tu deporte",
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
            // SELECTOR DE CANCHA
            Text(
                text = "Selecciona una cancha",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    color = Blanco,
                    border = BorderStroke(1.dp, Borde),
                    onClick = { menuAbierto = true }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = canchaSeleccionada?.nombre ?: "Seleccionar cancha",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeOscuro
                        )
                        Text(
                            text = "▾",
                            fontSize = 16.sp,
                            color = TextoSecundario
                        )
                    }
                }

                DropdownMenu(
                    expanded = menuAbierto,
                    onDismissRequest = { menuAbierto = false },
                    modifier = Modifier.background(Blanco)
                ) {
                    canchas.forEach { cancha ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = cancha.nombre,
                                        color = TextoPrincipal,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = cancha.estado,
                                        fontSize = 11.sp,
                                        color = if (cancha.estado == "DISPONIBLE") VerdeTexto else Rojo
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
                val esVoleibol = cancha.deporte.contains("volei", ignoreCase = true)
                val disponible = cancha.estado == "DISPONIBLE"

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Blanco,
                    border = BorderStroke(1.dp, Borde),
                    shadowElevation = 1.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (esVoleibol) AzulSuave else VerdeSuave),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = if (esVoleibol) "🏐" else "⚽", fontSize = 22.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = cancha.nombre,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextoPrincipal
                                )
                                Text(
                                    text = cancha.deporte,
                                    fontSize = 12.5.sp,
                                    color = TextoSecundario
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (disponible) VerdeSuave else RojoSuave
                            ) {
                                Text(
                                    text = if (disponible) "Disponible" else "Mantenimiento",
                                    color = if (disponible) VerdeTexto else Rojo,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(GrisCaja)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tarifa por hora",
                                fontSize = 12.5.sp,
                                color = TextoSecundario
                            )
                            Text(
                                text = formatoMoneda.format(cancha.tarifa),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = VerdeOscuro
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "ℹ ${cancha.restricciones}",
                            fontSize = 12.sp,
                            color = TextoSecundario,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // SELECTOR DE FECHA
            Text(
                text = "Selecciona una fecha",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(6.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                onClick = { mostrarCalendario = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "📅  $fechaMostrar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = VerdeOscuro
                    )
                    Text(
                        text = "Cambiar",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoSecundario
                    )
                }
            }

            if (mostrarCalendario) {
                val calendario = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                try {
                    calendario.time = formatoFecha.parse(fechaSeleccionada)!!
                } catch (_: Exception) { }

                val datePickerState = rememberDatePickerState(
                    initialSelectedDateMillis = calendario.timeInMillis
                )

                DatePickerDialog(
                    onDismissRequest = { mostrarCalendario = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                datePickerState.selectedDateMillis?.let {
                                    val seleccionada = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                                    seleccionada.timeInMillis = it
                                    fechaSeleccionada = formatoFecha.format(seleccionada.time)
                                    horarioSeleccionadoId = 0
                                    mensajeSeleccion = ""
                                }
                                mostrarCalendario = false
                            }
                        ) {
                            Text("Aceptar", color = VerdeOscuro, fontWeight = FontWeight.SemiBold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { mostrarCalendario = false }) {
                            Text("Cancelar", color = TextoSecundario)
                        }
                    }
                ) {
                    DatePicker(
                        state = datePickerState,
                        colors = DatePickerDefaults.colors(
                            selectedDayContainerColor = VerdeOscuro,
                            todayDateBorderColor = VerdeOscuro
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // HORARIOS DISPONIBLES
            Text(
                text = "Horarios disponibles",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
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
                    val seleccionado = horarioSeleccionadoId == horario.idHorario

                    val fondoCard = when {
                        ocupado -> RojoSuave.copy(alpha = 0.55f)
                        seleccionado -> VerdeSuave
                        else -> Blanco
                    }

                    val bordeCard = when {
                        ocupado -> RojoBorde
                        seleccionado -> VerdeOscuro
                        else -> Borde
                    }

                    val fondoPill = when {
                        ocupado -> RojoSuave
                        seleccionado -> VerdeOscuro
                        else -> VerdeSuave
                    }

                    val textoPill = when {
                        ocupado -> Rojo
                        seleccionado -> Blanco
                        else -> VerdeTexto
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            if (!ocupado) {
                                horarioSeleccionadoId = horario.idHorario
                                mensajeSeleccion = ""
                            }
                        },
                        enabled = !ocupado,
                        shape = RoundedCornerShape(12.dp),
                        color = fondoCard,
                        border = BorderStroke(if (seleccionado) 1.5.dp else 1.dp, bordeCard)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 15.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "🕒  ${horario.horaInicio} - ${horario.horaFin}",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (ocupado) TextoSecundario else TextoPrincipal
                            )

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = fondoPill
                            ) {
                                Text(
                                    text = when {
                                        ocupado -> "Ocupado"
                                        seleccionado -> "Seleccionado"
                                        else -> "Disponible"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = textoPill,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                if (horariosCancha.isEmpty()) {
                    item {
                        Text(
                            text = "No hay horarios registrados para esta cancha.",
                            color = TextoSecundario,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            // ALERTA DE VALIDACIÓN
            if (mensajeSeleccion.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(RojoSuave)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = mensajeSeleccion,
                        color = Rojo,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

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
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdeOscuro,
                    contentColor = Blanco
                )
            ) {
                Text(
                    text = "Continuar con la reserva",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // BOTÓN VOLVER
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(10.dp),
                color = GrisCaja,
                border = BorderStroke(1.dp, Borde),
                onClick = onVolver
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Volver al inicio",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = TextoPrincipal
                    )
                }
            }
        }
    }
}