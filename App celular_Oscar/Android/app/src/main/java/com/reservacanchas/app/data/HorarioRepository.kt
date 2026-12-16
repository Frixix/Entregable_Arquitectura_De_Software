package com.reservacanchas.app.data

import com.reservacanchas.app.models.Horario

object HorarioRepository {

    fun obtenerHorariosPrueba(): List<Horario> {
        return listOf(
            Horario(1, 1, "08:00", "09:00", true),
            Horario(2, 1, "09:00", "10:00", true),
            Horario(3, 1, "16:00", "17:00", true),
            Horario(4, 2, "17:00", "18:00", true),
            Horario(5, 2, "18:00", "19:00", true),
            Horario(6, 3, "10:00", "11:00", true)
        )
    }
}

