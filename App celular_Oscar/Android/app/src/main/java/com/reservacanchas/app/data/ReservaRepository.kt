package com.reservacanchas.app.data

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import com.reservacanchas.app.models.Reserva
import org.json.JSONObject
import java.util.concurrent.Callable
import java.util.concurrent.Executors

object ReservaRepository {

    private val executor = Executors.newSingleThreadExecutor()
    private val reservas = mutableStateListOf<Reserva>()

    fun obtenerReservasPrueba(): List<Reserva> {
        val usuario = UsuarioRepository.obtenerUsuarioPrueba()
        if (usuario.idUsuario <= 0) return reservas.toList()

        return try {
            val remotas = executor.submit(Callable<List<Reserva>> {
                val res = UsuarioRepository.getJson(
                    "${UsuarioRepository.BASE_URL}mis_reservas.php?id_usuario=${usuario.idUsuario}"
                ) ?: return@Callable reservas.toList()

                if (!res.optBoolean("ok", false)) return@Callable reservas.toList()

                val arr = res.optJSONArray("reservas") ?: return@Callable emptyList()
                val lista = mutableListOf<Reserva>()
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    lista.add(
                        Reserva(
                            idReserva = obj.getInt("id_reserva"),
                            idUsuario = obj.optInt("id_usuario", usuario.idUsuario),
                            idCancha = obj.optInt("id_cancha", 0),
                            idHorario = obj.optInt("id_horario", 0),
                            nombreCancha = obj.optString("nombre_cancha", ""),
                            fechaReserva = obj.optString("fecha_reserva", ""),
                            horaInicio = obj.optString("hora_inicio", "").take(5),
                            horaFin = obj.optString("hora_fin", "").take(5),
                            tarifaBase = obj.optDouble("tarifa_base", 0.0),
                            valorDescuento = obj.optDouble("valor_descuento", 0.0),
                            montoFinal = obj.optDouble("monto_final", 0.0),
                            estado = obj.optString("estado", "PENDIENTE"),
                            estadoPago = obj.optString("estado_pago", "PENDIENTE"),
                            metodoPago = obj.optString("metodo_pago", ""),
                            numeroFactura = obj.optString("numero_factura", "")
                        )
                    )
                }
                lista
            }).get()

            reservas.clear()
            reservas.addAll(remotas)
            reservas.toList()
        } catch (e: Exception) {
            e.printStackTrace()
            reservas.toList()
        }
    }

    fun registrarReserva(nuevaReserva: Reserva): Boolean {
        return try {
            val ok = executor.submit(Callable<Boolean> {
                val payload = JSONObject().apply {
                    put("id_usuario", nuevaReserva.idUsuario)
                    put("id_cancha", nuevaReserva.idCancha)
                    put("id_horario", nuevaReserva.idHorario)
                    put("fecha_reserva", nuevaReserva.fechaReserva)
                    put("tarifa_base", nuevaReserva.tarifaBase)
                    put("valor_descuento", nuevaReserva.valorDescuento)
                    put("monto_final", nuevaReserva.montoFinal)
                }
                val res = UsuarioRepository.postJson(
                    "${UsuarioRepository.BASE_URL}reservar.php",
                    payload
                ) ?: return@Callable false

                res.optBoolean("ok", false)
            }).get()

            if (ok) obtenerReservasPrueba()
            ok
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun registrarPago(
        idReserva: Int,
        metodoPago: String,
        estadoPago: String
    ): Reserva? {
        Log.d("SIRCD_API", "Intentando pagar reserva=$idReserva metodo=$metodoPago estado=$estadoPago")

        val metodosPermitidos = listOf("TARJETA", "TRANSFERENCIA", "EFECTIVO")
        val estadosPermitidos = listOf("PENDIENTE", "APROBADO", "RECHAZADO")
        if (metodoPago !in metodosPermitidos || estadoPago !in estadosPermitidos) {
            Log.e("SIRCD_API", "Metodo o estado no permitido: $metodoPago / $estadoPago")
            return null
        }

        val indice = reservas.indexOfFirst { it.idReserva == idReserva }
        val reserva = if (indice != -1) reservas[indice] else null

        if (reserva != null && reserva.estado == "CANCELADA") {
            Log.e("SIRCD_API", "No se puede pagar una reserva CANCELADA")
            return null
        }

        return try {
            val res = executor.submit(Callable<JSONObject?> {
                val payload = JSONObject().apply {
                    put("id_reserva", idReserva)
                    put("metodo_pago", metodoPago)
                    put("estado_pago", estadoPago)
                }
                UsuarioRepository.postJson(
                    "${UsuarioRepository.BASE_URL}pago.php",
                    payload
                )
            }).get() ?: return null

            if (!res.optBoolean("ok", false)) {
                Log.e("SIRCD_API", "pago.php devolvio ok=false: $res")
                return null
            }

            val base = reserva ?: Reserva(
                idReserva = idReserva,
                idUsuario = UsuarioRepository.obtenerUsuarioPrueba().idUsuario,
                idCancha = 0,
                idHorario = 0,
                nombreCancha = "",
                fechaReserva = "",
                horaInicio = "",
                horaFin = "",
                tarifaBase = 0.0,
                valorDescuento = 0.0,
                montoFinal = 0.0,
                estado = "PENDIENTE"
            )

            val reservaActualizada = base.copy(
                estado = res.optString("estado", if (estadoPago == "APROBADO") "CONFIRMADA" else base.estado),
                estadoPago = res.optString("estado_pago", estadoPago),
                metodoPago = res.optString("metodo_pago", metodoPago),
                numeroFactura = res.optString("numero_factura", "")
            )
            if (indice != -1) {
                reservas[indice] = reservaActualizada
            }
            obtenerReservasPrueba()
            reservaActualizada
        } catch (e: Exception) {
            Log.e("SIRCD_API", "Excepcion en registrarPago: ${e.message}", e)
            null
        }
    }

    fun cancelarReserva(idReserva: Int): Boolean {
        return try {
            val ok = executor.submit(Callable<Boolean> {
                val payload = JSONObject().apply {
                    put("id_reserva", idReserva)
                }
                val res = UsuarioRepository.postJson(
                    "${UsuarioRepository.BASE_URL}cancelar_reserva.php",
                    payload
                ) ?: return@Callable false

                res.optBoolean("ok", false)
            }).get()

            if (ok) {
                obtenerReservasPrueba()
            }
            ok
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}