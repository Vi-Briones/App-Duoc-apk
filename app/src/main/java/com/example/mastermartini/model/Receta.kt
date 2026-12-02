package com.example.mastermartini.model

import androidx.annotation.DrawableRes

data class Receta(
    val id: String,
    val titulo: String,
    val categoria: String,
    val tiempoPreparacion: String,
    val dificultad: String,
    @DrawableRes val imagenRes: Int,
    val ingredientes: List<String>,
    val pasos: List<String>
)