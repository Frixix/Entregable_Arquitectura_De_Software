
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reservacanchas.app.models.Usuario
import com.reservacanchas.app.data.UsuarioRepository

private val VerdeSIRCD = Color(0xFF2C5F2D)
private val VerdeClaroSIRCD = Color(0xFF97BC62)
private val FondoSIRCD = Color(0xFFF4F6F8)
private val TextoSIRCD = Color(0xFF333333)
private val GrisSIRCD = Color(0xFF666666)
private val RojoSIRCD = Color(0xFFC53030)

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

    val fondoDegradado = Brush.verticalGradient(
        colors = listOf(VerdeSIRCD, VerdeClaroSIRCD)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoDegradado)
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
            elevation = CardDefaults.cardElevation(
                defaultElevation = 8.dp
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 26.dp, vertical = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "🏟️ SIRCD",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = VerdeSIRCD
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "Sistema de Reserva de Canchas Deportivas",
                    fontSize = 12.sp,
                    color = GrisSIRCD
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "Iniciar sesión",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoSIRCD
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Ingresa tus datos para continuar",
                    fontSize = 14.sp,
                    color = GrisSIRCD
                )

                Spacer(modifier = Modifier.height(26.dp))

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        mensaje = ""
                    },
                    label = { Text("Correo electrónico") },
                    placeholder = { Text("ejemplo@correo.com") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(6.dp),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeSIRCD,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeSIRCD,
                        cursorColor = VerdeSIRCD
                    )
                )

                Spacer(modifier = Modifier.height(18.dp))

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
                                color = VerdeSIRCD
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            teclado?.hide()
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = VerdeSIRCD,
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                        focusedLabelColor = VerdeSIRCD,
                        cursorColor = VerdeSIRCD
                    )
                )

                if (mensaje.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = mensaje,
                        color = RojoSIRCD,
                        fontSize = 13.sp
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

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
                    shape = RoundedCornerShape(6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VerdeSIRCD,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "INGRESAR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                TextButton(
                    onClick = onCrearCuenta
                ) {
                    Text(
                        text = "¿No tienes cuenta? Crear cuenta",
                        color = VerdeSIRCD,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}
