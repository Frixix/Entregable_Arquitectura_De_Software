package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.CanchaRepository
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CanchasScreen(onVolver: () -> Unit) {
    val canchas = remember { CanchaRepository.obtenerCanchasPrueba() }
    val totalDisponibles = canchas.count { it.estado == "DISPONIBLE" }
    val totalMantenimiento = canchas.count { it.estado != "DISPONIBLE" }

    val formatoMoneda = NumberFormat.getCurrencyInstance(Locale("es", "CO")).apply {
        maximumFractionDigits = 0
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
                Text(text = "⚽", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Escenarios deportivos",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Disponibilidad de las canchas en tiempo real",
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
            // BADGE DE CONEXIÓN (estilo .badge-bd de la web)
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = VerdeSuave,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Text(
                    text = "• Conectado a la base de datos (sircd)",
                    color = VerdeTexto,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // FILA DE KPIs (estilo .kpi-grid de la web)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Disponible",
                    valor = totalDisponibles.toString(),
                    colorAcento = VerdeTexto
                )
                KpiMiniCard(
                    modifier = Modifier.weight(1f),
                    titulo = "Mantenimiento",
                    valor = totalMantenimiento.toString(),
                    colorAcento = Rojo
                )
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = canchas,
                    key = { it.idCancha }
                ) { cancha ->
                    val disponible = cancha.estado == "DISPONIBLE"
                    val esVoleibol = cancha.deporte.contains("volei", ignoreCase = true)
                    val iconoFondo = if (esVoleibol) AzulSuave else VerdeSuave
                    val iconoEmoji = if (esVoleibol) "🏐" else "⚽"

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Blanco,
                        border = BorderStroke(1.dp, Borde),
                        shadowElevation = 1.dp
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            // CABECERA DE LA CANCHA (.cancha-header)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(iconoFondo),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(text = iconoEmoji, fontSize = 26.sp)
                                }

                                Spacer(modifier = Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cancha.nombre,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoPrincipal
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (disponible) VerdeSuave else RojoSuave
                                        ) {
                                            Text(
                                                text = if (disponible) "● Disponible" else "● Mantenimiento",
                                                color = if (disponible) VerdeTexto else Rojo,
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }

                                        Text(
                                            text = cancha.deporte,
                                            fontSize = 12.sp,
                                            color = TextoSecundario
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // CAJA DE TARIFAS (.tarifas-box)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GrisCaja)
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Institucional",
                                        fontSize = 11.5.sp,
                                        color = TextoSecundario
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${formatoMoneda.format(cancha.tarifaInstitucional)} / h",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoPrincipal
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Externo",
                                        fontSize = 11.5.sp,
                                        color = TextoSecundario
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${formatoMoneda.format(cancha.tarifa)} / h",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoPrincipal
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // RESTRICCIONES (.cancha-nota)
                            Text(
                                text = "ℹ ${cancha.restricciones}",
                                fontSize = 12.sp,
                                color = TextoSecundario,
                                lineHeight = 17.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // BOTÓN DE ESTADO (estilo .btn-principal / .btn-deshabilitado)
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp),
                                shape = RoundedCornerShape(10.dp),
                                color = if (disponible) VerdeOscuro else DeshabilitadoFondo
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (disponible) "Disponible para reserva" else "No disponible",
                                        color = if (disponible) Blanco else DeshabilitadoTexto,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp
                                    )
                                }
                            }
                        }
                    }
                }

                if (canchas.isEmpty()) {
                    item {
                        Text(
                            text = "No hay canchas registradas.",
                            color = TextoSecundario,
                            modifier = Modifier.padding(16.dp)
                        )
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
private fun KpiMiniCard(
    modifier: Modifier = Modifier,
    titulo: String,
    valor: String,
    colorAcento: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Blanco,
        border = BorderStroke(1.dp, Borde),
        shadowElevation = 1.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(colorAcento)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = titulo,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoSecundario
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = valor,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colorAcento)
            )
        }
    }
}