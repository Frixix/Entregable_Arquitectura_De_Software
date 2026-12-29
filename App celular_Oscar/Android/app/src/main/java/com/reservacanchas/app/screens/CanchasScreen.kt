
package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.CanchaRepository
import com.reservacanchas.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CanchasScreen(onVolver: () -> Unit) {

    val canchas = CanchaRepository.obtenerCanchasPrueba()

    val formatoMoneda = NumberFormat.getCurrencyInstance(
        Locale("es", "CO")
    ).apply {
        maximumFractionDigits = 0
    }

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
                text = "Consultar canchas",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Conoce nuestros escenarios deportivos",
                fontSize = 12.sp,
                color = Blanco.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {

            Text(
                text = "Escenarios disponibles",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = canchas,
                    key = { it.idCancha }
                ) { cancha ->

                    val disponible = cancha.estado == "DISPONIBLE"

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
                                text = "🏟️ ${cancha.nombre}",
                                fontSize = 17.sp,
                                color = VerdePrincipal,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "DEPORTE",
                                fontSize = 11.sp,
                                color = TextoSecundario,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = cancha.deporte,
                                fontSize = 14.sp,
                                color = TextoPrincipal,
                                fontWeight = FontWeight.Medium
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "TARIFA POR HORA",
                                fontSize = 11.sp,
                                color = TextoSecundario,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(3.dp))

                            Text(
                                text = formatoMoneda.format(cancha.tarifa),
                                fontSize = 18.sp,
                                color = VerdePrincipal,
                                fontWeight = FontWeight.Bold
                            )

                            Spacer(modifier = Modifier.height(10.dp))

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (disponible) {
                                    EstadoDisponible.copy(alpha = 0.12f)
                                } else {
                                    EstadoOcupado.copy(alpha = 0.12f)
                                }
                            ) {
                                Text(
                                    text = if (disponible) {
                                        "● DISPONIBLE"
                                    } else {
                                        "● NO DISPONIBLE"
                                    },
                                    modifier = Modifier.padding(
                                        horizontal = 11.dp,
                                        vertical = 7.dp
                                    ),
                                    color = if (disponible) {
                                        EstadoDisponible
                                    } else {
                                        EstadoOcupado
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            HorizontalDivider(color = BordeSuave)

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Restricciones",
                                fontSize = 12.sp,
                                color = TextoSecundario,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = cancha.restricciones,
                                fontSize = 12.sp,
                                color = TextoPrincipal,
                                lineHeight = 18.sp
                            )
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

            Spacer(modifier = Modifier.height(10.dp))

            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePrincipal
                )
            ) {
                Text(
                    text = "Volver al inicio",
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
            }
        }
    }
}
