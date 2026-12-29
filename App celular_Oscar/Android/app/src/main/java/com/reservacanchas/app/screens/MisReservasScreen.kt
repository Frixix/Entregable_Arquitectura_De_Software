package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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

    var filtroSeleccionado by remember { mutableStateOf("TODAS") }
    var reservaACancelar by remember { mutableStateOf<Reserva?>(null) }
    var mensajeCancelacion by remember { mutableStateOf("") }
    var esErrorCancelacion by remember { mutableStateOf(false) }

    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
    }

    val reservasFiltradas = remember(reservas, filtroSeleccionado) {
        when (filtroSeleccionado) {
            "PENDIENTE" -> reservas.filter { it.estado == "PENDIENTE" }
            "CONFIRMADA" -> reservas.filter { it.estado == "CONFIRMADA" || it.estado == "COMPLETADA" }
            "CANCELADA" -> reservas.filter { it.estado == "CANCELADA" }
            else -> reservas
        }
    }

    // MODAL DE CONFIRMACIÓN (estilo .modal-card de la versión web)
    if (reservaACancelar != null) {
        Dialog(onDismissRequest = { reservaACancelar = null }) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                shadowElevation = 12.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(RojoSuave),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "🗑️", fontSize = 26.sp)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Cancelar reserva",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "¿Estás seguro de que deseas cancelar la reserva de " +
                                "${reservaACancelar?.nombreCancha} del ${reservaACancelar?.fechaReserva}?",
                        fontSize = 14.sp,
                        color = TextoSecundario,
                        textAlign = TextAlign.Center,
                        lineHeight = 20.sp
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = GrisCaja,
                            border = BorderStroke(1.dp, Borde),
                            onClick = { reservaACancelar = null }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Volver",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextoPrincipal
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = Rojo,
                            onClick = {
                                val id = reservaACancelar!!.idReserva
                                val resultado = ReservaRepository.cancelarReserva(id)

                                reservas = ReservaRepository.obtenerReservasPrueba()
                                    .filter { it.idUsuario == idUsuarioActual }

                                esErrorCancelacion = !resultado
                                mensajeCancelacion = if (resultado) {
                                    "La reserva fue cancelada correctamente."
                                } else {
                                    "No fue posible cancelar la reserva."
                                }

                                reservaACancelar = null
                            }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Sí, cancelar",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Blanco
                                )
                            }
                        }
                    }
                }
            }
        }
    }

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
                Text(text = "📋", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mis reservas",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Consulta el estado de tus reservas deportivas",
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
            // TABS DE FILTRO (estilo .tabs-filtro de la web)
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TabFiltroWeb("Todas", filtroSeleccionado == "TODAS") {
                        filtroSeleccionado = "TODAS"
                    }
                    TabFiltroWeb("Pendientes", filtroSeleccionado == "PENDIENTE") {
                        filtroSeleccionado = "PENDIENTE"
                    }
                    TabFiltroWeb("Confirmadas", filtroSeleccionado == "CONFIRMADA") {
                        filtroSeleccionado = "CONFIRMADA"
                    }
                    TabFiltroWeb("Canceladas", filtroSeleccionado == "CANCELADA") {
                        filtroSeleccionado = "CANCELADA"
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ALERTA DE RESULTADO (.alerta de la web)
            if (mensajeCancelacion.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (esErrorCancelacion) RojoSuave else VerdeSuave)
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = mensajeCancelacion,
                        color = if (esErrorCancelacion) Rojo else VerdeTexto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = reservasFiltradas,
                    key = { it.idReserva }
                ) { reserva ->
                    val colorEstado = when (reserva.estado) {
                        "CONFIRMADA", "COMPLETADA" -> VerdeTexto
                        "PENDIENTE" -> PendienteTexto
                        "CANCELADA" -> CanceladaTexto
                        else -> TextoSecundario
                    }

                    val fondoEstado = when (reserva.estado) {
                        "CONFIRMADA", "COMPLETADA" -> VerdeSuave
                        "PENDIENTE" -> PendienteFondo
                        "CANCELADA" -> CanceladaFondo
                        else -> GrisCaja
                    }

                    val colorPago = when (reserva.estadoPago) {
                        "APROBADO" -> VerdeTexto
                        "RECHAZADO" -> Rojo
                        else -> PendienteTexto
                    }

                    val fondoPago = when (reserva.estadoPago) {
                        "APROBADO" -> VerdeSuave
                        "RECHAZADO" -> RojoSuave
                        else -> PendienteFondo
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Blanco,
                        border = BorderStroke(1.dp, Borde),
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            // CABECERA (.reserva-titulo-row)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = reserva.nombreCancha.ifBlank { "Cancha deportiva" },
                                        fontSize = 16.sp,
                                        color = TextoPrincipal,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GrisCaja
                                    ) {
                                        Text(
                                            text = "#${reserva.idReserva}",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = TextoSecundario,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = fondoEstado
                                ) {
                                    Text(
                                        text = reserva.estado,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorEstado
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // META FECHA Y HORARIO
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "📅 ${reserva.fechaReserva}",
                                    fontSize = 13.sp,
                                    color = TextoSecundario
                                )
                                Text(
                                    text = "🕒 ${reserva.horaInicio} - ${reserva.horaFin}",
                                    fontSize = 13.sp,
                                    color = TextoSecundario
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // CAJA DE RESUMEN DEL PAGO (estilo .tarifas-box)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GrisCaja)
                                    .padding(horizontal = 14.dp, vertical = 12.dp)
                            ) {
                                FilaValor(
                                    "Tarifa base",
                                    formatoMoneda.format(reserva.tarifaBase)
                                )
                                FilaValor(
                                    "Descuento",
                                    formatoMoneda.format(reserva.valorDescuento)
                                )

                                Spacer(modifier = Modifier.height(6.dp))
                                HorizontalDivider(color = Borde)
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "TOTAL",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoPrincipal
                                    )
                                    Text(
                                        text = formatoMoneda.format(reserva.montoFinal),
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VerdeOscuro
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // ESTADO DEL PAGO
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Estado del pago",
                                    fontSize = 12.5.sp,
                                    color = TextoSecundario
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = fondoPago
                                ) {
                                    Text(
                                        text = reserva.estadoPago,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colorPago
                                    )
                                }
                            }

                            // FACTURA
                            if (reserva.estadoPago == "APROBADO" && reserva.numeroFactura.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Comprobante: ${reserva.numeroFactura}",
                                    color = VerdeTexto,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            // ACCIONES
                            val puedePagar = reserva.estadoPago != "APROBADO" && reserva.estado != "CANCELADA"
                            val puedeCancelar = reserva.estado != "CANCELADA" &&
                                    reserva.estado != "COMPLETADA" &&
                                    reserva.estadoPago != "APROBADO"

                            if (puedePagar || puedeCancelar) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (puedePagar) {
                                        Button(
                                            onClick = { onPagar(reserva) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = VerdeOscuro,
                                                contentColor = Blanco
                                            )
                                        ) {
                                            Text(
                                                text = "Pagar",
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.5.sp
                                            )
                                        }
                                    }

                                    if (puedeCancelar) {
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(42.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            color = RojoSuave,
                                            border = BorderStroke(1.dp, RojoBorde),
                                            onClick = { reservaACancelar = reserva }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = "Cancelar",
                                                    color = Rojo,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 13.5.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (reservasFiltradas.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Blanco,
                            border = BorderStroke(1.dp, Borde)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = "📋", fontSize = 36.sp)
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "No tienes reservas en esta categoría.",
                                    color = TextoSecundario,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN VOLVER (estilo .btn-modal-secundario de la web)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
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

@Composable
private fun TabFiltroWeb(
    texto: String,
    activo: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (activo) VerdeOscuro else Blanco,
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            text = texto,
            color = if (activo) Blanco else TextoSecundario,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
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
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = concepto,
            fontSize = 12.5.sp,
            color = TextoSecundario
        )
        Text(
            text = valor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextoPrincipal
        )
    }
}
