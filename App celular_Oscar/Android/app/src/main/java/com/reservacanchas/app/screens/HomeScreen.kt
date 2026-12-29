package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
    val iniciales = nombreUsuario
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "US" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
    ) {
        // ENCABEZADO OSCURO (estilo Sidebar de la versión web)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(VerdeSidebar)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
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
                        text = "SIRCD",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blanco
                    )
                    Text(
                        text = "Reservas deportivas",
                        fontSize = 12.sp,
                        color = Blanco.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de usuario (estilo .sidebar-user de la web)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Blanco.copy(alpha = 0.08f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(VerdeOscuro),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = iniciales,
                        color = Blanco,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = nombreUsuario,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Blanco
                    )
                    Text(
                        text = tipoUsuario.lowercase().replaceFirstChar { it.uppercase() },
                        fontSize = 12.sp,
                        color = Blanco.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // CONTENIDO PRINCIPAL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            Text(
                text = "Menú principal",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoPrincipal
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Selecciona la opción que deseas realizar",
                fontSize = 13.sp,
                color = TextoSecundario
            )

            Spacer(modifier = Modifier.height(16.dp))

            when (tipoUsuario.uppercase()) {
                "USUARIO", "EXTERNO" -> {
                    OpcionMenuWeb(
                        icono = "🏟️",
                        titulo = "Consultar canchas",
                        descripcion = "Explora los escenarios deportivos",
                        onClick = onConsultarCanchas
                    )
                    OpcionMenuWeb(
                        icono = "📅",
                        titulo = "Disponibilidad",
                        descripcion = "Consulta fechas y horarios disponibles",
                        onClick = onVerDisponibilidad
                    )
                    OpcionMenuWeb(
                        icono = "📋",
                        titulo = "Mis reservas",
                        descripcion = "Consulta y gestiona tus reservas",
                        onClick = onMisReservas
                    )
                    OpcionMenuWeb(
                        icono = "👤",
                        titulo = "Mi perfil",
                        descripcion = "Consulta tu información personal",
                        onClick = onMiPerfil
                    )
                }

                "ADMINISTRADOR" -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(VerdeSuave)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Panel de acceso administrativo",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VerdeTexto
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    OpcionMenuWeb(
                        icono = "🏟️",
                        titulo = "Consultar canchas",
                        descripcion = "Explora los escenarios deportivos",
                        onClick = onConsultarCanchas
                    )
                    OpcionMenuWeb(
                        icono = "👤",
                        titulo = "Mi perfil",
                        descripcion = "Consulta tu información personal",
                        onClick = onMiPerfil
                    )
                }

                else -> {
                    Text(
                        text = "No se reconoce el tipo de usuario.",
                        color = Rojo,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // BOTÓN CERRAR SESIÓN (estilo web)
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            shape = RoundedCornerShape(10.dp),
            color = RojoSuave,
            border = BorderStroke(1.dp, RojoBorde),
            onClick = onCerrarSesion
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                contentAlignment = Alignment.Center
            ) {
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

@Composable
fun OpcionMenuWeb(
    icono: String,
    titulo: String,
    descripcion: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = Blanco,
        border = BorderStroke(1.dp, Borde),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(VerdeSuave),
                contentAlignment = Alignment.Center
            ) {
                Text(text = icono, fontSize = 22.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoPrincipal
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = descripcion,
                    fontSize = 12.sp,
                    color = TextoSecundario
                )
            }

            Text(
                text = "›",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextoSecundario
            )
        }
    }
}