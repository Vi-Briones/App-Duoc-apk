package com.example.mastermartini.data

import com.example.mastermartini.R
import com.example.mastermartini.model.Receta

class RecetaRepository {
    fun obtenerRecetas(): List<Receta> = listOf(
        Receta(
            id = "rec_1",
            titulo = "Ganache Brillante de Chocolate",
            categoria = "Chocolatería",
            tiempoPreparacion = "25 min",
            dificultad = "Fácil",
            imagenRes = R.drawable.chocolateria,
            ingredientes = listOf(
                "500 g de cobertura Master Martini Caravella",
                "250 ml de crema vegetal Master Martini",
                "40 g de mantequilla sin sal"
            ),
            pasos = listOf(
                "Calienta la crema vegetal hasta que comience a hervir suavemente.",
                "Vierte la crema caliente sobre el chocolate troceado y deja reposar 2 minutos.",
                "Mezcla desde el centro hacia afuera hasta lograr una emulsión brillante.",
                "Agrega la mantequilla y deja templar antes de bañar tus tortas."
            )
        ),
        Receta(
            id = "rec_2",
            titulo = "Crema Chantilly Firme para Vitrina",
            categoria = "Cremas",
            tiempoPreparacion = "15 min",
            dificultad = "Fácil",
            imagenRes = R.drawable.crema,
            ingredientes = listOf(
                "1 litro de crema Decor Up refrigerada (4°C)",
                "1 cucharadita de esencia de vainilla"
            ),
            pasos = listOf(
                "Enfría el bowl de la batidora durante 10 minutos.",
                "Bate la crema a velocidad media hasta que forme picos firmes.",
                "Incorpora la vainilla al final con movimientos suaves."
            )
        ),
        Receta(
            id = "rec_3",
            titulo = "Milhojas Crujiente Clásica",
            categoria = "Masas",
            tiempoPreparacion = "45 min",
            dificultad = "Media",
            imagenRes = R.drawable.hojaldre,
            ingredientes = listOf(
                "500 g de masa de hojaldre laminada",
                "400 g de manjar pastelero",
                "Azúcar flor para espolvorear"
            ),
            pasos = listOf(
                "Estira la masa a 3 mm de grosor y pincha toda la superficie con tenedor.",
                "Hornea a 190°C por 18 minutos hasta dorar parejo.",
                "Intercala capas de hojaldre frío con manjar y termina con azúcar flor."
            )
        )
    )

    fun obtenerPorId(id: String): Receta? = obtenerRecetas().find { it.id == id }
}