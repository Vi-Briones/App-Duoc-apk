package com.example.mastermartini.model

import android.net.Uri
import androidx.annotation.DrawableRes
import com.example.mastermartini.R

/** Miniatura de un video del catálogo. */
sealed interface MiniaturaCatalogo {
    /** Imagen incluida en la app (res/drawable). */
    data class Recurso(@param:DrawableRes val id: Int) : MiniaturaCatalogo

    /** Foto elegida en el formulario y aún no subida. */
    data class Galeria(val uri: Uri) : MiniaturaCatalogo

    /** Foto guardada en S3 (URL prefirmada temporal). */
    data class Remota(val url: String) : MiniaturaCatalogo
}

/**
 * Imágenes de la app que el backend conoce por nombre (miniaturaPredeterminada).
 * Deben coincidir con contenido-service (ReglasVideo).
 */
enum class MiniaturaPredeterminada(val clave: String, @param:DrawableRes val drawable: Int, val nombre: String) {
    CHOCOLATE("chocolateria", R.drawable.chocolateria, "Chocolate"),
    CREMA("crema", R.drawable.crema, "Crema"),
    HOJALDRE("hojaldre", R.drawable.hojaldre, "Hojaldre");

    companion object {
        fun deClave(clave: String?): MiniaturaPredeterminada? = entries.find { it.clave == clave }
        fun deDrawable(@DrawableRes id: Int): MiniaturaPredeterminada? = entries.find { it.drawable == id }
    }
}

/**
 * Video del catálogo del backend (contenido-service). El MP4 vive en un bucket S3 privado:
 * [url] es una URL prefirmada que vence en [urlExpiraEnMs].
 */
data class VideoCatalogo(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val url: String,
    val miniatura: MiniaturaCatalogo,
    val vistas: Long = 0,
    val urlExpiraEnMs: Long = Long.MAX_VALUE
)
