package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.models.Usuario
import com.reservacanchas.app.ui.theme.*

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
                Text(text = "👤", fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mi perfil",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = Blanco
                )
                Text(
                    text = "Consulta tu información personal",
                    fontSize = 12.sp,
                    color = Blanco.copy(alpha = 0.72f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // TARJETA DE PERFIL
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(14.dp),
                color = Blanco,
                border = BorderStroke(1.dp, Borde),
                shadowElevation = 1.dp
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
                        color = VerdeOscuro
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = iniciales.ifEmpty { "U" },
                                fontSize = 27.sp,
                                fontWeight = FontWeight.Bold,
                                color = Blanco
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = usuario.nombreCompleto,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = GrisCaja
                    ) {
                        Text(
                            text = usuario.tipoUsuario,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoSecundario,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = Borde)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Información personal",
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // CAJA DE DATOS (estilo .tarifas-box de la web)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(GrisCaja)
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        DatoPerfil("🆔 Código", usuario.codigoUsuario ?: "No asignado")
                        HorizontalDivider(color = Borde, modifier = Modifier.padding(vertical = 4.dp))
                        DatoPerfil("✉️ Correo electrónico", usuario.correo)
                        HorizontalDivider(color = Borde, modifier = Modifier.padding(vertical = 4.dp))
                        DatoPerfil("📞 Teléfono", usuario.telefono ?: "No registrado")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Estado de la cuenta",
                            fontSize = 13.sp,
                            color = TextoSecundario
                        )

                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (usuario.activo) VerdeSuave else RojoSuave
                        ) {
                            Text(
                                text = if (usuario.activo) "● Activo" else "● Inactivo",
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (usuario.activo) VerdeTexto else Rojo
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN VOLVER AL INICIO
            Button(
                onClick = onVolver,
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
                    text = "Volver al inicio",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // BOTÓN CERRAR SESIÓN (estilo web)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(10.dp),
                color = RojoSuave,
                border = BorderStroke(1.dp, RojoBorde),
                onClick = onCerrarSesion
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cerrar sesión",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Rojo
                    )
                }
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
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = etiqueta,
            fontSize = 11.5.sp,
            color = TextoSecundario
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = valor,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextoPrincipal
        )
    }
}