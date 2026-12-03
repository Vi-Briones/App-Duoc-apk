package com.example.mastermartini.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import androidx.core.content.edit
import com.example.mastermartini.model.VideoCatalogo

/**
 * Videos del catálogo que el cliente guardó en su perfil.
 * Es un object para que Videos, Reproductor y Perfil compartan la misma lista.
 * Se guarda en el teléfono (solo los ids), separada por cuenta: al volver a entrar
 * con el mismo correo, el cliente encuentra sus videos guardados.
 */
object GuardadosRepository {

    private const val ARCHIVO = "mm_guardados"
    private const val PREFIJO = "ids_"

    // Solo guardamos los ids de los videos, el más reciente primero
    private val idsGuardados = mutableStateListOf<Long>()
    private var prefs: SharedPreferences? = null
    private var cuenta: String? = null

    fun iniciar(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    }

    /** Al iniciar sesión (o al restaurarla): carga los guardados de esa cuenta. */
    fun cargarDe(correo: String) {
        cuenta = correo.trim().lowercase()
        val guardados = prefs?.getString(PREFIJO + cuenta, "").orEmpty()
            .split(",").mapNotNull { it.toLongOrNull() }
        idsGuardados.clear()
        idsGuardados.addAll(guardados)
    }

    fun estaGuardado(videoId: Long): Boolean = videoId in idsGuardados

    /** Si ya está guardado lo quita; si no, lo agrega al inicio. */
    fun alternar(videoId: Long) {
        if (videoId in idsGuardados) {
            idsGuardados.remove(videoId)
        } else {
            idsGuardados.add(0, videoId)
        }
        persistir()
    }

    /** Quita un video de la lista. */
    fun quitar(videoId: Long) {
        idsGuardados.remove(videoId)
        persistir()
    }

    /** Al cerrar sesión: deja de mostrar la lista (queda guardada para esa cuenta). */
    fun limpiar() {
        idsGuardados.clear()
        cuenta = null
    }

    /** Videos guardados que siguen en el catálogo (si el administrador quitó uno, no aparece). */
    fun obtenerGuardados(): List<VideoCatalogo> =
        idsGuardados.mapNotNull { id -> CatalogoVideosRepository.obtenerPorId(id) }

    private fun persistir() {
        val clave = cuenta ?: return
        prefs?.edit { putString(PREFIJO + clave, idsGuardados.joinToString(",")) }
    }
}
