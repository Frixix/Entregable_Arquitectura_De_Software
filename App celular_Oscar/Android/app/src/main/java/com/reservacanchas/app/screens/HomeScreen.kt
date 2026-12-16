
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.ui.theme.*

@Composable
fun HomeScreen(
    tipoUsuario: String,
    nombreUsuario: String,
    onConsultarCanchas: () -> Unit,
    onVerDisponibilidad: () -> Unit,
    onMisReservas: () -> Unit,
    onMiPerfil: () -> Unit,
    onCerrarSesion: () -> Unit
) {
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
                .padding(vertical = 18.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🏟️ SIRCD",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Sistema de Reserva de Canchas Deportivas",
                fontSize = 12.sp,
                color = Blanco
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Bienvenido, $nombreUsuario",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = Blanco
            )
        }

        // CONTENIDO PRINCIPAL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = FondoTarjeta
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp)
                ) {

                    Text(
                        text = "Menú principal",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Text(
                        text = "Selecciona la opción que deseas realizar:",
                        fontSize = 13.sp,
                        color = TextoSecundario
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    when (tipoUsuario.uppercase()) {

                        "USUARIO", "EXTERNO" -> {

                            OpcionMenu(
                                titulo = "🔎  Consultar canchas",
                                descripcion = "Explora los escenarios deportivos",
                                onClick = onConsultarCanchas
                            )

                            OpcionMenu(
                                titulo = "📅  Disponibilidad",
                                descripcion = "Consulta fechas y horarios disponibles",
                                onClick = onVerDisponibilidad
                            )

                            OpcionMenu(
                                titulo = "📋  Mis reservas",
                                descripcion = "Consulta y gestiona tus reservas",
                                onClick = onMisReservas
                            )

                            OpcionMenu(
                                titulo = "👤  Mi perfil",
                                descripcion = "Consulta tu información personal",
                                onClick = onMiPerfil
                            )
                        }

                        "ADMINISTRADOR" -> {

                            Text(
                                text = "Panel de acceso administrativo",
                                fontSize = 13.sp,
                                color = TextoSecundario
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OpcionMenu(
                                titulo = "🔎  Consultar canchas",
                                descripcion = "Explora los escenarios deportivos",
                                onClick = onConsultarCanchas
                            )

                            OpcionMenu(
                                titulo = "👤  Mi perfil",
                                descripcion = "Consulta tu información personal",
                                onClick = onMiPerfil
                            )
                        }

                        else -> {
                            Text(
                                text = "No se reconoce el tipo de usuario.",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        // CERRAR SESIÓN
        Button(
            onClick = onCerrarSesion,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp)
                .height(48.dp),
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = EstadoOcupado
            )
        ) {
            Text(
                text = "Cerrar sesión",
                fontWeight = FontWeight.Bold,
                color = Blanco
            )
        }
    }
}

@Composable
fun OpcionMenu(
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = Blanco
        ),
        border = BorderStroke(1.dp, BordeSuave),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Button(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Blanco,
                contentColor = VerdePrincipal
            ),
            shape = RoundedCornerShape(8.dp),
            elevation = null,
            contentPadding = PaddingValues(
                horizontal = 14.dp,
                vertical = 10.dp
            )
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = titulo,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdePrincipal
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = descripcion,
                    fontSize = 11.sp,
                    color = TextoSecundario
                )
            }
        }
    }
}
