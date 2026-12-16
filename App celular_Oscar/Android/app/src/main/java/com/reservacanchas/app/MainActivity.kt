
package com.reservacanchas.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.mapSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.reservacanchas.app.data.UsuarioRepository
import com.reservacanchas.app.models.Usuario
import com.reservacanchas.app.models.Reserva

import com.reservacanchas.app.screens.RegisterScreen
import com.reservacanchas.app.screens.LoginScreen
import com.reservacanchas.app.screens.HomeScreen
import com.reservacanchas.app.screens.CanchasScreen
import com.reservacanchas.app.screens.DisponibilidadScreen
import com.reservacanchas.app.screens.CrearReservaScreen
import com.reservacanchas.app.screens.MisReservasScreen
import com.reservacanchas.app.screens.MiPerfilScreen
import com.reservacanchas.app.screens.PaymentScreen
import com.reservacanchas.app.screens.FacturaScreen

import com.reservacanchas.app.ui.theme.ReservaCanchasTheme

private val UsuarioStateSaver = mapSaver<Usuario?>(
    save = { usuario ->
        if (usuario == null) {
            mapOf("vacio" to true)
        } else {
            mapOf(
                "idUsuario" to usuario.idUsuario,
                "tipoUsuario" to usuario.tipoUsuario,
                "codigoUsuario" to usuario.codigoUsuario,
                "nombreCompleto" to usuario.nombreCompleto,
                "correo" to usuario.correo,
                "telefono" to usuario.telefono,
                "activo" to usuario.activo,
                "contrasena" to usuario.contrasena
            )
        }
    },
    restore = { datos ->
        if (datos["vacio"] == true) {
            null
        } else {
            Usuario(
                idUsuario = datos["idUsuario"] as Int,
                tipoUsuario = datos["tipoUsuario"] as String,
                codigoUsuario = datos["codigoUsuario"] as String?,
                nombreCompleto = datos["nombreCompleto"] as String,
                correo = datos["correo"] as String,
                telefono = datos["telefono"] as String?,
                activo = datos["activo"] as Boolean,
                contrasena = datos["contrasena"] as String?
            )
        }
    }
)

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ReservaCanchasTheme {

                var pantallaActual by rememberSaveable {
                    mutableStateOf("login")
                }

                var usuarioActual by rememberSaveable(
                    stateSaver = UsuarioStateSaver
                ) {
                    mutableStateOf<Usuario?>(null)
                }

                var canchaSeleccionadaId by rememberSaveable {
                    mutableIntStateOf(0)
                }

                var horarioSeleccionadoId by rememberSaveable {
                    mutableIntStateOf(0)
                }

                var fechaSeleccionada by rememberSaveable {
                    mutableStateOf("")
                }

                var reservaSeleccionada by remember {
                    mutableStateOf<Reserva?>(null)
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFF5F7FA)
                ) {

                    when (pantallaActual) {

                        "login" -> {
                            LoginScreen(
                                onLoginExitoso = { usuario ->
                                    usuarioActual = usuario
                                    pantallaActual = "inicio"
                                },
                                onCrearCuenta = {
                                    pantallaActual = "registro"
                                }
                            )
                        }

                        "registro" -> {
                            RegisterScreen(
                                onVolver = {
                                    pantallaActual = "login"
                                },
                                onRegistroExitoso = {
                                        nombre, correo, telefono, contrasena ->

                                    val nuevoUsuario =
                                        UsuarioRepository.registrarUsuario(
                                            nombre = nombre,
                                            correo = correo,
                                            telefono = telefono,
                                            contrasena = contrasena
                                        )

                                    if (nuevoUsuario != null) {
                                        usuarioActual = nuevoUsuario
                                        pantallaActual = "inicio"
                                        true
                                    } else {
                                        false
                                    }
                                }
                            )
                        }

                        "perfil" -> {
                            val usuario = usuarioActual

                            if (usuario != null) {
                                MiPerfilScreen(
                                    onVolver = {
                                        pantallaActual = "inicio"
                                    },
                                    onCerrarSesion = {
                                        usuarioActual = null
                                        reservaSeleccionada = null
                                        pantallaActual = "login"
                                    },
                                    usuario = usuario
                                )
                            }
                        }

                        "canchas" -> {
                            CanchasScreen(
                                onVolver = {
                                    pantallaActual = "inicio"
                                }
                            )
                        }

                        "disponibilidad" -> {
                            DisponibilidadScreen(
                                onVolver = {
                                    pantallaActual = "inicio"
                                },
                                onContinuar = {
                                        canchaId, horarioId, fecha ->

                                    canchaSeleccionadaId = canchaId
                                    horarioSeleccionadoId = horarioId
                                    fechaSeleccionada = fecha

                                    pantallaActual = "crearReserva"
                                }
                            )
                        }

                        "crearReserva" -> {
                            val usuario = usuarioActual

                            if (usuario != null) {
                                CrearReservaScreen(
                                    idCancha = canchaSeleccionadaId,
                                    idHorario = horarioSeleccionadoId,
                                    fecha = fechaSeleccionada,
                                    idUsuario = usuario.idUsuario,
                                    onVolver = {
                                        pantallaActual = "disponibilidad"
                                    },
                                    onConfirmar = {
                                        pantallaActual = "reservaConfirmada"
                                    }
                                )
                            }
                        }

                        "reservaConfirmada" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "¡Reserva confirmada!",
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF183B56)
                                )

                                Spacer(modifier = Modifier.height(24.dp))

                                Button(
                                    onClick = {
                                        pantallaActual = "inicio"
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Volver al inicio")
                                }
                            }
                        }

                        "reservas" -> {
                            val usuario = usuarioActual

                            if (usuario != null) {
                                MisReservasScreen(
                                    onVolver = {
                                        pantallaActual = "inicio"
                                    },
                                    idUsuarioActual = usuario.idUsuario,
                                    onPagar = { reserva ->
                                        reservaSeleccionada = reserva
                                        pantallaActual = "pago"
                                    }
                                )
                            }
                        }

                        "pago" -> {
                            val reserva = reservaSeleccionada

                            if (reserva != null) {
                                PaymentScreen(
                                    reserva = reserva,
                                    onPagoFinalizado = { reservaPagada ->
                                        reservaSeleccionada = reservaPagada
                                        pantallaActual = "factura"
                                    },
                                    onVolver = {
                                        pantallaActual = "reservas"
                                    }
                                )
                            }
                        }

                        "factura" -> {
                            val reserva = reservaSeleccionada
                            val usuario = usuarioActual

                            if (reserva != null && usuario != null) {
                                FacturaScreen(
                                    reserva = reserva,
                                    nombreUsuario = usuario.nombreCompleto,
                                    onVolver = {
                                        pantallaActual = "reservas"
                                    }
                                )
                            }
                        }

                        "inicio" -> {
                            HomeScreen(
                                tipoUsuario = usuarioActual?.tipoUsuario ?: "",
                                nombreUsuario = usuarioActual?.nombreCompleto ?: "",
                                onConsultarCanchas = {
                                    pantallaActual = "canchas"
                                },
                                onVerDisponibilidad = {
                                    pantallaActual = "disponibilidad"
                                },
                                onMisReservas = {
                                    pantallaActual = "reservas"
                                },
                                onMiPerfil = {
                                    pantallaActual = "perfil"
                                },
                                onCerrarSesion = {
                                    usuarioActual = null
                                    reservaSeleccionada = null
                                    pantallaActual = "login"
                                }
                            )
                        }

                        else -> {
                            LoginScreen(
                                onLoginExitoso = { usuario ->
                                    usuarioActual = usuario
                                    pantallaActual = "inicio"
                                },
                                onCrearCuenta = {
                                    pantallaActual = "registro"
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
