package com.example.mastermartini.data.productos

import java.text.Normalizer

/** Ficha informativa de un producto Master Martini, ya traducida para mostrar. */
data class ProductoInfo(
    val codigo: String,
    /** Nombre del envase (puede venir en italiano o francés). */
    val nombre: String,
    /** Línea o submarca: "Golden Cioc", "Caravella"... (sin repetir "Master Martini"). */
    val linea: String?,
    val cantidad: String?,
    val imagenUrl: String?,
    val imagenChicaUrl: String?,
    /** Alérgenos en español: "Leche", "Frutos secos"... */
    val alergenos: List<String>,
    /** Puede contener trazas de... (en español). */
    val trazas: List<String>,
    /** Letra A–E, o null si no hay dato. */
    val nutriscore: String?,
    val ingredientes: String?
)

/** Reglas para convertir los datos de Open Food Facts en información clara en español. */
object TraductorProductos {

    private val ALERGENOS = mapOf(
        "milk" to "Leche",
        "gluten" to "Gluten",
        "nuts" to "Frutos secos",
        "peanuts" to "Maní",
        "eggs" to "Huevo",
        "soybeans" to "Soya",
        "sesame-seeds" to "Sésamo",
        "sulphur-dioxide-and-sulphites" to "Sulfitos",
        "lupin" to "Lupino",
        "celery" to "Apio",
        "mustard" to "Mostaza",
        "fish" to "Pescado",
        "crustaceans" to "Crustáceos",
        "molluscs" to "Moluscos"
    )

    /** ¿La marca del producto es Master Martini? (ignora mayúsculas, tildes y espacios). */
    fun esMasterMartini(marcas: String?): Boolean =
        marcas?.split(',')?.any { normalizar(it) == "mastermartini" } == true

    /** Convierte un producto de la API; devuelve null si no es Master Martini o no tiene código. */
    fun desdeApi(p: ProductoOff): ProductoInfo? {
        val codigo = p.code?.takeIf { it.isNotBlank() } ?: return null
        if (!esMasterMartini(p.brands)) return null
        val nombre = listOf(p.productNameEs, p.productName, p.genericNameEs)
            .firstOrNull { !it.isNullOrBlank() }?.trim() ?: return null
        return ProductoInfo(
            codigo = codigo,
            nombre = nombre,
            linea = linea(p.brands),
            cantidad = p.quantity?.takeIf { it.isNotBlank() }?.trim(),
            imagenUrl = p.imageFrontUrl?.takeIf { it.startsWith("https://") },
            imagenChicaUrl = (p.imageFrontSmallUrl ?: p.imageFrontUrl)?.takeIf { it.startsWith("https://") },
            alergenos = traducirAlergenos(p.allergensTags),
            trazas = traducirAlergenos(p.tracesTags),
            nutriscore = nutriscore(p.nutriscoreGrade),
            ingredientes = (p.ingredientsTextEs?.takeIf { it.isNotBlank() } ?: p.ingredientsText)
                ?.takeIf { it.isNotBlank() }?.trim()
        )
    }

    /** "en:milk" -> "Leche". Las etiquetas desconocidas se omiten; sin repetidos. */
    fun traducirAlergenos(etiquetas: List<String>?): List<String> =
        etiquetas.orEmpty()
            .mapNotNull { ALERGENOS[it.substringAfter(':').lowercase()] }
            .distinct()

    /** Solo A–E; "unknown" o "not-applicable" -> null. */
    fun nutriscore(grado: String?): String? =
        grado?.trim()?.uppercase()?.takeIf { it.length == 1 && it[0] in 'A'..'E' }

    /** Explicación breve del Nutri-Score para el cliente. */
    fun explicarNutriscore(letra: String?): String = when (letra) {
        "A" -> "A: muy buena calidad nutricional."
        "B" -> "B: buena calidad nutricional."
        "C" -> "C: calidad nutricional media."
        "D" -> "D: calidad nutricional baja; consumo moderado."
        "E" -> "E: calidad nutricional muy baja; consumo ocasional."
        else -> "Sin información de Nutri-Score."
    }

    /** "Golden Cioc, Master Martini" -> "Golden Cioc". Null si solo dice Master Martini. */
    fun linea(marcas: String?): String? =
        marcas?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && normalizar(it) != "mastermartini" }
            ?.distinctBy { normalizar(it) }
            ?.joinToString(", ")
            ?.takeIf { it.isNotBlank() }

    /** true si la ficha sirve al cliente: trae ingredientes o alérgenos. */
    fun tieneInformacion(p: ProductoInfo): Boolean =
        p.alergenos.isNotEmpty() || !p.ingredientes.isNullOrBlank()

    /** Minúsculas, sin tildes ni espacios: para comparar textos. */
    fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{Mn}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9]"), "")
}
