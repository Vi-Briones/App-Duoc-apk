package com.example.mastermartini.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.model.VideoCatalogo
import java.text.Normalizer

/** ViewModel de la lista de videos: catálogo en línea, búsqueda y guardados. */
class VideosViewModel : ViewModel() {

    var busqueda by mutableStateOf("")
        private set

    /** Videos del catálogo que coinciden con la búsqueda (por título o categoría). */
    val videosFiltrados: List<VideoCatalogo>
        get() {
            val texto = normalizar(busqueda)
            val todos = CatalogoVideosRepository.obtenerVideos()
            if (texto.isBlank()) return todos
            return todos.filter {
                normalizar(it.titulo).contains(texto) || normalizar(it.categoria).contains(texto)
            }
        }

    /** Pide el catálogo al servidor (al entrar y con "Reintentar"). */
    fun recargar() {
        viewModelScope.launch { CatalogoVideosRepository.recargar() }
    }

    val cargando: Boolean get() = CatalogoVideosRepository.cargando
    val errorCarga: String? get() = CatalogoVideosRepository.error

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    // ----- Guardados -----
    fun estaGuardado(videoId: Long): Boolean = GuardadosRepository.estaGuardado(videoId)

    fun alternarGuardado(videoId: Long) {
        GuardadosRepository.alternar(videoId)
    }

    /** Quita tildes y mayúsculas: así "chocolateria" encuentra "Chocolatería". */
    private fun normalizar(texto: String): String =
        Normalizer.normalize(texto, Normalizer.Form.NFD)
            .replace(Regex("\\p{M}"), "")
            .lowercase()
            .trim()
}
