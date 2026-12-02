package com.example.mastermartini.data

import com.example.mastermartini.model.Evento

class EventoRepository {
    fun obtenerEventos(): List<Evento> = listOf(
        Evento(
            id = "ev_1",
            titulo = "Taller Presencial: Tortas de Vitrina",
            fecha = "Sábado 12 de Diciembre",
            horario = "10:00 a 13:00 hrs",
            lugarOModalidad = "Presencial · Centro Técnico Master Martini, Santiago",
            descripcion = "Jornada práctica enfocada en decoración rápida, estabilidad de cremas y cálculo de costos."
        ),
        Evento(
            id = "ev_2",
            titulo = "Clase en Vivo: Chocolatería Navideña",
            fecha = "Miércoles 16 de Diciembre",
            horario = "18:30 a 19:45 hrs",
            lugarOModalidad = "Online · Transmisión en directo",
            descripcion = "Aprende a preparar figuras y baños de chocolate de alta rotación para campañas de fin de año."
        ),
        Evento(
            id = "ev_3",
            titulo = "Encuentro de Panaderos Tradicionales",
            fecha = "Viernes 18 de Diciembre",
            horario = "15:00 a 17:30 hrs",
            lugarOModalidad = "Presencial · Salón de Eventos Providencia",
            descripcion = "Degustación de nuevas líneas de margarinas y hojaldres junto a nuestros maestros pasteleros."
        )
    )

    fun obtenerPorId(id: String): Evento? = obtenerEventos().find { it.id == id }
}