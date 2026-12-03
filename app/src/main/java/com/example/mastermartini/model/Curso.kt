package com.example.mastermartini.model

import androidx.annotation.DrawableRes

/** Pregunta de "Comprueba lo que aprendiste" al final de una lección. */
data class Pregunta(
    val texto: String,
    val opciones: List<String>,
    val correcta: Int,          // índice de la opción correcta
    val explicacion: String
)

data class Leccion(
    val id: String,
    val orden: Int,
    val titulo: String,
    val duracion: String,
    val resumen: String,
    val preguntas: List<Pregunta> = emptyList(),
    /** Receta para "Ponlo en práctica" al terminar la lección, o null si no hay. */
    val recetaId: String? = null
)

data class Curso(
    val id: String,
    val titulo: String,
    val instructor: String,
    val nivel: String,
    val descripcion: String,
    @param:DrawableRes val imagenRes: Int,
    val lecciones: List<Leccion>
)

/** Insignia que el cliente gana al avanzar en los cursos. */
data class Logro(
    val id: String,
    val titulo: String,
    val descripcion: String
)
