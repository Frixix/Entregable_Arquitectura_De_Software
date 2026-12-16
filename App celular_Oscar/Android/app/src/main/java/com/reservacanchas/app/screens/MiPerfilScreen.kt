
package com.reservacanchas.app.screens

import com.reservacanchas.app.models.Usuario
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VerdePerfil = Color(0xFF2C5F2D)
private val VerdeClaroPerfil = Color(0xFF97BC62)
private val FondoPerfil = Color(0xFFF4F6F8)
private val GrisPerfil = Color(0xFF666666)
private val TextoPerfil = Color(0xFF333333)

@Composable
fun MiPerfilScreen(
    onVolver: () -> Unit,
    onCerrarSesion: () -> Unit,
    usuario: Usuario
) {
    val iniciales = usuario.nombreCompleto
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoPerfil)
    ) {

        // ENCABEZADO
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdePerfil)
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            Text(
                text = "🏟️ SIRCD",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Mi perfil",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Consulta tu información personal",
                fontSize = 12.sp,
                color = Color.White.copy(alpha = 0.9f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(3.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    // AVATAR
                    Surface(
                        modifier = Modifier.size(76.dp),
                        shape = CircleShape,
                        color = VerdePerfil
                    ) {
                        Box(
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = iniciales.ifEmpty { "U" },
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = usuario.nombreCompleto,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPerfil
                    )

                    Spacer(modifier = Modifier.height(5.dp))

                    Text(
                        text = usuario.tipoUsuario,
                        fontSize = 13.sp,
                        color = GrisPerfil
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    HorizontalDivider(
                        color = Color(0xFFE0E0E0)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Información personal",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = VerdePerfil
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    DatoPerfil("🆔 Código", usuario.codigoUsuario ?: "No asignado")

                    DatoPerfil("✉️ Correo electrónico", usuario.correo)

                    DatoPerfil("📞 Teléfono", usuario.telefono ?: "No registrado")

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Estado de la cuenta",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 12.sp,
                        color = GrisPerfil
                    )

                    Spacer(modifier = Modifier.height(7.dp))

                    Surface(
                        modifier = Modifier.align(Alignment.Start),
                        shape = RoundedCornerShape(8.dp),
                        color = if (usuario.activo) {
                            Color(0xFFE8F5E9)
                        } else {
                            Color(0xFFFFEBEE)
                        }
                    ) {
                        Text(
                            text = if (usuario.activo) "● ACTIVO" else "● INACTIVO",
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 8.dp
                            ),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (usuario.activo) {
                                Color(0xFF168447)
                            } else {
                                Color(0xFFC62828)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VerdePerfil
                )
            ) {
                Text(
                    text = "Volver al inicio",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onCerrarSesion,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFC53030)
                )
            ) {
                Text(
                    text = "Cerrar sesión",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DatoPerfil(
    etiqueta: String,
    valor: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Text(
            text = etiqueta,
            fontSize = 12.sp,
            color = GrisPerfil
        )

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = valor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = TextoPerfil
        )
    }
}
