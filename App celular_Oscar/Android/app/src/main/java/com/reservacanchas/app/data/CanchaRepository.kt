
package com.reservacanchas.app.data

import com.reservacanchas.app.models.Cancha

object CanchaRepository {

    fun obtenerCanchasPrueba(): List<Cancha> {
        return listOf(
            Cancha(
                idCancha = 1,
                nombre = "Cancha Multiple A",
                deporte = "Microfutbol / Baloncesto",
                tarifa = 35000.0,
                estado = "DISPONIBLE",
                restricciones = "Calzado deportivo limpio obligatorio; no ingreso de alimentos."
            ),
            Cancha(
                idCancha = 2,
                nombre = "Cancha Sintetica Norte",
                deporte = "Futbol 5",
                tarifa = 60000.0,
                estado = "DISPONIBLE",
                restricciones = "Guayos de multitaco permitidos; no taches metalicos."
            ),
            Cancha(
                idCancha = 3,
                nombre = "Coliseo Voleibol 1",
                deporte = "Voleibol",
                tarifa = 25000.0,
                estado = "MANTENIMIENTO",
                restricciones = "En revision de piso y malla; no disponible para reservas."
            )
        )
    }
}
