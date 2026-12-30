package com.reservacanchas.app.data

import com.reservacanchas.app.models.Horario
import java.util.concurrent.Callable
import java.util.concurrent.Executors

object HorarioRepository {

    private val executor = Executors.newSingleThreadExecutor()

    fun obtenerHorariosPrueba(): List<Horario> {
        return try {
            executor.submit(Callable<List<Horario>> {
                val res = UsuarioRepository.getJson("${UsuarioRepository.BASE_URL}horarios.php")
                    ?: return@Callable emptyList()

                if (!res.optBoolean("ok", false)) return@Callable emptyList()

                val arr = res.optJSONArray("horarios") ?: return@Callable emptyList()
                val lista = mutableListOf<Horario>()

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    lista.add(
                        Horario(
                            idHorario = obj.getInt("id_horario"),
                            idCancha = obj.getInt("id_cancha"),
                            horaInicio = obj.optString("hora_inicio", "").take(5),
                            horaFin = obj.optString("hora_fin", "").take(5),
                            activo = obj.optInt("activo", 1) == 1,
                            tarifaBase = obj.optDouble("tarifa_base", 0.0),
                            valorDescuento = obj.optDouble("valor_descuento", 0.0),
                            montoFinal = obj.optDouble("monto_final", 0.0)
                        )
                    )
                }
                lista
            }).get()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
