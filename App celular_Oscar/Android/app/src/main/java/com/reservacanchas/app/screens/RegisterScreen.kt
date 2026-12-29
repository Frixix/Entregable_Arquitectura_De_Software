package com.reservacanchas.app.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.ui.theme.*

@Composable
fun RegisterScreen(
    onVolver: () -> Unit,
    onRegistroExitoso: (String, String, String, String) -> Boolean
) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoApp)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Franja superior estilo Login Hero de la versión web
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(VerdeOscuro)
                        .padding(horizontal = 24.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(VerdeLima),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "⚽", fontSize = 28.sp)
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "Reserva de Canchas",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Blanco
                    )
                    Text(
                        text = "Sistema de escenarios deportivos · SIRCD",
                        fontSize = 13.sp,
                        color = Blanco.copy(alpha = 0.88f)
                    )
                }

                // Panel del formulario estilo web
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Crear cuenta",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Completa tus datos para registrarte",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    EtiquetaCampo("Nombre completo")
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            mensaje = ""
                        },
                        placeholder = { Text("Ej. Juan Pérez", color = TextoSecundario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Blanco,
                            unfocusedContainerColor = CampoFondo,
                            focusedTextColor = TextoPrincipal,
                            unfocusedTextColor = TextoPrincipal,
                            cursorColor = VerdeOscuro
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    EtiquetaCampo("Correo electrónico")
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            mensaje = ""
                        },
                        placeholder = { Text("ejemplo@correo.com", color = TextoSecundario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Blanco,
                            unfocusedContainerColor = CampoFondo,
                            focusedTextColor = TextoPrincipal,
                            unfocusedTextColor = TextoPrincipal,
                            cursorColor = VerdeOscuro
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    EtiquetaCampo("Teléfono")
                    OutlinedTextField(
                        value = telefono,
                        onValueChange = {
                            telefono = it
                            mensaje = ""
                        },
                        placeholder = { Text("Ej. 300 123 4567", color = TextoSecundario) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Blanco,
                            unfocusedContainerColor = CampoFondo,
                            focusedTextColor = TextoPrincipal,
                            unfocusedTextColor = TextoPrincipal,
                            cursorColor = VerdeOscuro
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    EtiquetaCampo("Contraseña")
                    OutlinedTextField(
                        value = contrasena,
                        onValueChange = {
                            contrasena = it
                            mensaje = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        visualTransformation = if (mostrarContrasena) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        trailingIcon = {
                            TextButton(
                                onClick = { mostrarContrasena = !mostrarContrasena }
                            ) {
                                Text(
                                    text = if (mostrarContrasena) "OCULTAR" else "VER",
                                    color = VerdeOscuro,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = VerdeOscuro,
                            unfocusedBorderColor = Borde,
                            focusedContainerColor = Blanco,
                            unfocusedContainerColor = CampoFondo,
                            focusedTextColor = TextoPrincipal,
                            unfocusedTextColor = TextoPrincipal,
                            cursorColor = VerdeOscuro
                        )
                    )

                    if (mensaje.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(RojoSuave)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = mensaje,
                                color = Rojo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = {
                            when {
                                nombre.isBlank() ||
                                        correo.isBlank() ||
                                        telefono.isBlank() ||
                                        contrasena.isBlank() -> {
                                    mensaje = "Completa todos los campos."
                                }

                                !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(correo.trim()).matches() -> {
                                    mensaje = "Ingresa un correo válido."
                                }

                                else -> {
                                    val registroExitoso = onRegistroExitoso(
                                        nombre.trim(),
                                        correo.trim(),
                                        telefono.trim(),
                                        contrasena
                                    )

                                    if (!registroExitoso) {
                                        mensaje =
                                            "Este correo electrónico ya está registrado. Intenta con otro correo."
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VerdeOscuro,
                            contentColor = Blanco
                        )
                    ) {
                        Text(
                            text = "Registrarme",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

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
                                text = "Volver al inicio de sesión",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = TextoPrincipal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EtiquetaCampo(texto: String) {
    Text(
        text = texto,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextoPrincipal,
        modifier = Modifier.padding(bottom = 6.dp)
    )
}