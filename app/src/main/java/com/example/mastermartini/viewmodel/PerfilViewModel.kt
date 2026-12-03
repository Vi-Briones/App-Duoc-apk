package com.example.mastermartini.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.data.UsuarioSesion
import com.example.mastermartini.data.CursoRepository
import com.example.mastermartini.data.ProgresoCursosRepository
import com.example.mastermartini.data.ReglasLogros
import com.example.mastermartini.model.Logro
import com.example.mastermartini.model.VideoCatalogo

/** ViewModel del perfil. Si usuario es null, no hay sesión. */
class PerfilViewModel(
    private val authRepository: AuthRepository = AuthRepository()
) : ViewModel() {

    // Al cambiar (por ejemplo al cerrar sesión), la pantalla se actualiza
    var usuario by mutableStateOf<UsuarioSesion?>(authRepository.obtenerUsuarioActual())
        private set

    init {
        // Los guardados se muestran con los datos del catálogo: si aún no se cargó, se pide
        if (CatalogoVideosRepository.obtenerVideos().isEmpty()) {
            viewModelScope.launch { CatalogoVideosRepository.recargar() }
        }
    }

    val haySesion: Boolean
        get() = usuario != null

    /** Iniciales para el avatar, por ejemplo "Luisana Rivero" -> "LR". */
    val iniciales: String
        get() = (usuario?.nombre ?: "")
            .split(" ")
            .filter { it.isNotBlank() }
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")

    // ----- Insignias de los cursos -----
    /** Todas las insignias, cada una con si ya la ganó (true) o no (false). */
    val logros: List<Pair<Logro, Boolean>>
        get() {
            val cursos = CursoRepository().obtenerCursos()
            val ganados = ReglasLogros.ganados(
                cursos, ProgresoCursosRepository.completadas, ProgresoCursosRepository.perfectas
            ).toSet()
            return ReglasLogros.todos(cursos).map { it to (it in ganados) }
        }

    // ----- Videos guardados -----
    val videosGuardados: List<VideoCatalogo>
        get() = GuardadosRepository.obtenerGuardados()

    /** Desmarcar un video lo elimina de la lista de guardados. */
    fun quitarGuardado(videoId: Long) {
        GuardadosRepository.quitar(videoId)
    }

    /** Cierra la sesión (los guardados quedan en el teléfono para esa cuenta). */
    fun cerrarSesion() {
        authRepository.cerrarSesion()
        GuardadosRepository.limpiar()
        usuario = null
    }
}
