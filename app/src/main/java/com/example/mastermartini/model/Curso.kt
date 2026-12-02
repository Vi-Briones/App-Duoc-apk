package com.example.mastermartini.model

import androidx.annotation.DrawableRes

data class Leccion(
    val id: String,
    val orden: Int,
    val titulo: String,
    val duracion: String,
    val resumen: String
)

data class Curso(
    val id: String,
    val titulo: String,
    val instructor: String,
    val nivel: String,
    val descripcion: String,
    @DrawableRes val imagenRes: Int,
    val lecciones: List<Leccion>
)