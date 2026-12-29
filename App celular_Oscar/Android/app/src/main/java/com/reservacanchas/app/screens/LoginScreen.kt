package com.reservacanchas.app.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.data.UsuarioRepository
import com.reservacanchas.app.models.Usuario
import com.reservacanchas.app.ui.theme.*

@Composable
fun LoginScreen(
    onLoginExitoso: (Usuario) -> Unit,
    onCrearCuenta: () -> Unit
) {
    var correo by remember { mutableStateOf("") }
    var contrasena by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var mostrarContrasena by remember { mutableStateOf(false) }

    val teclado = LocalSoftwareKeyboardController.current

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
                        .padding(horizontal = 24.dp, vertical = 26.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = "Bienvenido 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextoPrincipal
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Usa la misma cuenta de la app web",
                        fontSize = 14.sp,
                        color = TextoSecundario
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "Correo o código de usuario",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoPrincipal
                    )
                    Spacer(modifier = Modifier.height(6.dp))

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

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Contraseña",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = TextoPrincipal
                    )
                    Spacer(modifier = Modifier.height(6.dp))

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
                            TextButton(onClick = { mostrarContrasena = !mostrarContrasena }) {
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
                        keyboardActions = KeyboardActions(
                            onDone = { teclado?.hide() }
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
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = {
                            val correoLimpio = correo.trim()

                            when {
                                correoLimpio.isBlank() || contrasena.isBlank() -> {
                                    mensaje = "Ingresa tu correo y contraseña."
                                }
                                !android.util.Patterns.EMAIL_ADDRESS
                                    .matcher(correoLimpio).matches() -> {
                                    mensaje = "Ingresa un correo electrónico válido."
                                }
                                else -> {
                                    teclado?.hide()
                                    val usuario = UsuarioRepository.validarAcceso(
                                        correo = correoLimpio,
                                        contrasena = contrasena
                                    )
                                    if (usuario == null) {
                                        mensaje = "Correo o contraseña incorrectos."
                                    } else {
                                        onLoginExitoso(usuario)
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
                            text = "Ingresar →",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "• Conectado a la base de datos compartida",
                        color = VerdeTexto,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "¿No tienes cuenta?",
                            color = TextoSecundario,
                            fontSize = 13.sp
                        )
                        TextButton(
                            onClick = onCrearCuenta,
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                        ) {
                            Text(
                                text = "Crear cuenta",
                                color = VerdeOscuro,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}