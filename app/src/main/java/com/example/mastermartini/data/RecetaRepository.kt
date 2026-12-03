package com.example.mastermartini.data

import com.example.mastermartini.R
import com.example.mastermartini.model.Ingrediente
import com.example.mastermartini.model.Receta
import com.example.mastermartini.model.Unidad

class RecetaRepository {
    fun obtenerRecetas(): List<Receta> = listOf(
        Receta(
            id = "rec_1",
            titulo = "Ganache Brillante de Chocolate",
            categoria = "Chocolatería",
            tiempoPreparacion = "25 min",
            dificultad = "Fácil",
            imagenRes = R.drawable.chocolateria,
            porcionesBase = 12,
            ingredientes = listOf(
                Ingrediente(500.0, Unidad.GRAMOS, "cobertura Master Martini Caravella"),
                Ingrediente(250.0, Unidad.MILILITROS, "crema vegetal Master Martini"),
                Ingrediente(40.0, Unidad.GRAMOS, "mantequilla sin sal")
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
            porcionesBase = 12,
            ingredientes = listOf(
                Ingrediente(1.0, Unidad.LITROS, "crema Decor Up refrigerada (4°C)"),
                Ingrediente(1.0, Unidad.CUCHARADITAS, "esencia de vainilla")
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
            porcionesBase = 8,
            ingredientes = listOf(
                Ingrediente(500.0, Unidad.GRAMOS, "masa de hojaldre laminada"),
                Ingrediente(400.0, Unidad.GRAMOS, "manjar pastelero"),
                Ingrediente(null, null, "Azúcar flor para espolvorear")
            ),
            pasos = listOf(
                "Estira la masa a 3 mm de grosor y pincha toda la superficie con tenedor.",
                "Hornea a 190°C por 18 minutos hasta dorar parejo.",
                "Intercala capas de hojaldre frío con manjar y termina con azúcar flor."
            )
        ),
        Receta(
            id = "rec_4",
            titulo = "Queque de Vainilla con Crema",
            categoria = "Pastelería",
            tiempoPreparacion = "50 min",
            dificultad = "Fácil",
            imagenRes = R.drawable.crema,
            porcionesBase = 4,
            ingredientes = listOf(
                Ingrediente(120.0, Unidad.GRAMOS, "harina sin polvos de hornear"),
                Ingrediente(100.0, Unidad.GRAMOS, "azúcar"),
                Ingrediente(2.0, Unidad.UNIDADES, "huevos", nombreSingular = "huevo"),
                Ingrediente(60.0, Unidad.MILILITROS, "crema vegetal Master Martini"),
                Ingrediente(40.0, Unidad.MILILITROS, "aceite vegetal"),
                Ingrediente(1.0, Unidad.CUCHARADITAS, "polvos de hornear"),
                Ingrediente(0.5, Unidad.CUCHARADITAS, "esencia de vainilla")
            ),
            pasos = listOf(
                "Precalienta el horno a 180°C y engrasa un molde de queque.",
                "Bate los huevos con el azúcar hasta que la mezcla esté espumosa y clara.",
                "Agrega la crema, el aceite y la vainilla sin dejar de batir.",
                "Incorpora la harina tamizada con los polvos de hornear con movimientos envolventes.",
                "Vierte en el molde y hornea 35 minutos, hasta que un palito salga seco."
            )
        )
    )

    fun obtenerPorId(id: String): Receta? = obtenerRecetas().find { it.id == id }
}
