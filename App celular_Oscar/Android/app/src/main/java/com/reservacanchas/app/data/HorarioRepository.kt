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
                    ?: return@Callable horariosPorDefecto()

                if (!res.optBoolean("ok", false)) return@Callable horariosPorDefecto()

                val arr = res.optJSONArray("horarios") ?: return@Callable horariosPorDefecto()
                val lista = mutableListOf<Horario>()

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    lista.add(
                        Horario(
                            idHorario = obj.getInt("id_horario"),
                            idCancha = obj.getInt("id_cancha"),
                            horaInicio = obj.optString("hora_inicio", "").take(5),
                            horaFin = obj.optString("hora_fin", "").take(5),
                            activo = obj.optInt("activo", 1) == 1
                        )
                    )
                }
                lista.ifEmpty { horariosPorDefecto() }
            }).get()
        } catch (e: Exception) {
            horariosPorDefecto()
        }
    }

    private fun horariosPorDefecto(): List<Horario> = listOf(
        Horario(1, 1, "08:00", "09:00", true),
        Horario(2, 1, "09:00", "10:00", true),
        Horario(3, 1, "16:00", "17:00", true),
        Horario(4, 2, "17:00", "18:00", true),
        Horario(5, 2, "18:00", "19:00", true),
        Horario(6, 3, "10:00", "11:00", true)
    )
}