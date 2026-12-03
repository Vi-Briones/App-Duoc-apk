package com.example.mastermartini.model

import androidx.annotation.DrawableRes

data class Receta(
    val id: String,
    val titulo: String,
    val categoria: String,
    val tiempoPreparacion: String,
    val dificultad: String,
    @param:DrawableRes val imagenRes: Int,
    /** Porciones que rinden las cantidades escritas en [ingredientes]. */
    val porcionesBase: Int,
    val ingredientes: List<Ingrediente>,
    val pasos: List<String>
)

/** Unidad de medida de un ingrediente, con su nombre en singular y plural. */
enum class Unidad(val singular: String, val plural: String) {
    GRAMOS("g", "g"),
    KILOS("kg", "kg"),
    MILILITROS("ml", "ml"),
    LITROS("litro", "litros"),
    CUCHARADITAS("cucharadita", "cucharaditas"),
    CUCHARADAS("cucharada", "cucharadas"),
    /** Se cuenta por unidades: "2 huevos". */
    UNIDADES("", "")
}

/**
 * Ingrediente de una receta. Si [cantidad] es null (por ejemplo "azúcar flor para espolvorear"),
 * no cambia al calcular porciones.
 */
data class Ingrediente(
    val cantidad: Double?,
    val unidad: Unidad?,
    /** Nombre en plural o general: "huevos", "crema vegetal Master Martini". */
    val nombre: String,
    /** Nombre cuando la cantidad es 1 (solo para UNIDADES): "huevo". */
    val nombreSingular: String = nombre
)
