package com.reservacanchas.app.data

import java.util.concurrent.Callable
import java.util.concurrent.Executors

/** Horarios ocupados por cualquier usuario, desde cualquiera de las aplicaciones. */
object DisponibilidadRepository {

    private const val VIGENCIA_MS = 15_000L

    private val executor = Executors.newSingleThreadExecutor()
    private var fechaConsultada = ""
    private var consultadoEn = 0L
    private var ocupados: Set<Pair<Int, Int>> = emptySet()

    /** Se consulta una vez por fecha y se recuerda unos segundos; el servidor valida al reservar. */
    fun estaOcupado(
        idCancha: Int,
        idHorario: Int,
        fecha: String
    ): Boolean {
        val vencido = System.currentTimeMillis() - consultadoEn > VIGENCIA_MS
        if (fecha != fechaConsultada || vencido) {
            ocupados = consultarOcupados(fecha)
            fechaConsultada = fecha
            consultadoEn = System.currentTimeMillis()
        }
        return (idCancha to idHorario) in ocupados
    }

    /** Obliga a consultar de nuevo, por ejemplo después de reservar o cancelar. */
    fun olvidar() {
        consultadoEn = 0L
    }

    private fun consultarOcupados(fecha: String): Set<Pair<Int, Int>> = try {
        executor.submit(Callable<Set<Pair<Int, Int>>> {
            val arr = UsuarioRepository
                .getJson("${UsuarioRepository.BASE_URL}disponibilidad.php?fecha=$fecha")
                ?.optJSONArray("horarios")
                ?: return@Callable emptySet()

            (0 until arr.length())
                .map { arr.getJSONObject(it) }
                .filter { !it.getBoolean("disponible") }
                .map { it.getInt("id_cancha") to it.getInt("id_horario") }
                .toSet()
        }).get()
    } catch (e: Exception) {
        emptySet()
    }
}
