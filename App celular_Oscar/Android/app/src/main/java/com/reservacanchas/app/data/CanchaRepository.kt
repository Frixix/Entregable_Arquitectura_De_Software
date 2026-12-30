package com.reservacanchas.app.data

import com.reservacanchas.app.models.Cancha
import java.util.concurrent.Callable
import java.util.concurrent.Executors

object CanchaRepository {

    private val executor = Executors.newSingleThreadExecutor()

    fun obtenerCanchasPrueba(): List<Cancha> {
        return try {
            executor.submit(Callable<List<Cancha>> {
                val res = UsuarioRepository.getJson("${UsuarioRepository.BASE_URL}canchas.php")
                    ?: return@Callable emptyList()

                if (!res.optBoolean("ok", false)) return@Callable emptyList()

                val arr = res.optJSONArray("canchas") ?: return@Callable emptyList()
                val lista = mutableListOf<Cancha>()

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    lista.add(
                        Cancha(
                            idCancha = obj.getInt("id_cancha"),
                            nombre = obj.optString("nombre", ""),
                            deporte = obj.optString("deporte", ""),
                            tarifa = obj.optDouble("tarifa", 0.0),
                            estado = obj.optString("estado", "DISPONIBLE"),
                            restricciones = if (obj.isNull("restricciones")) "" else obj.optString("restricciones", ""),
                            tarifaInstitucional = obj.optDouble("tarifa_institucional", obj.optDouble("tarifa", 0.0))
                        )
                    )
                }
                lista
            }).get()
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}