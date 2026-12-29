
package com.reservacanchas.app.screens
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VerdeRegistro = Color(0xFF2C5F2D)
private val VerdeClaroRegistro = Color(0xFF97BC62)
private val GrisRegistro = Color(0xFF666666)
private val TextoRegistro = Color(0xFF333333)
private val RojoRegistro = Color(0xFFC53030)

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

    val fondoVerde = Brush.verticalGradient(
        colors = listOf(VerdeRegistro, VerdeClaroRegistro)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoVerde)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 400.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏟️ SIRCD",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeRegistro
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Sistema de Reserva de Canchas Deportivas",
                    fontSize = 12.sp,
                    color = GrisRegistro
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Crear cuenta",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoRegistro
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Completa tus datos para registrarte",
                    fontSize = 13.sp,
                    color = GrisRegistro
                )

                Spacer(modifier = Modifier.height(22.dp))

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        mensaje = ""
                    },
                    label = { Text("Nombre completo") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Text
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeRegistro,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeRegistro,
                        cursorColor = VerdeRegistro
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        mensaje = ""
                    },
                    label = { Text("Correo electrónico") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeRegistro,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeRegistro,
                        cursorColor = VerdeRegistro
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {
                        telefono = it
                        mensaje = ""
                    },
                    label = { Text("Teléfono") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeRegistro,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeRegistro,
                        cursorColor = VerdeRegistro
                    )
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = contrasena,
                    onValueChange = {
                        contrasena = it
                        mensaje = ""
                    },
                    label = { Text("Contraseña") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    visualTransformation = if (mostrarContrasena) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(
                            onClick = {
                                mostrarContrasena = !mostrarContrasena
                            }
                        ) {
                            Text(
                                text = if (mostrarContrasena) "OCULTAR" else "VER",
                                color = VerdeRegistro
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeRegistro,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeRegistro,
                        cursorColor = VerdeRegistro
                    )
                )

                if (mensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = mensaje,
                        color = RojoRegistro,
                        fontSize = 13.sp
                    )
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
                                    mensaje = "Este correo electrónico ya está registrado. Intenta con otro correo."
                                }
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeRegistro,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "REGISTRARME",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onVolver,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = VerdeRegistro
                    )
                ) {
                    Text("Volver al inicio de sesión")
                }
            }
        }
    }
}
