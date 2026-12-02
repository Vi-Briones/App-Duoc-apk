package com.example.mastermartini.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.data.UsuarioSesion
import com.example.mastermartini.model.Video
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** ViewModel del perfil. Si usuario es null, no hay sesión. */
class PerfilViewModel : ViewModel() {

    companion object {
        // Mantiene los cambios de perfil y la foto al navegar entre Inicio y Perfil
        private var correoOriginalSesion: String? = null
        private var usuarioEditado by mutableStateOf<UsuarioSesion?>(null)
        private val _fotoPerfilUri = MutableStateFlow<String?>(null)
    }

    private val authRepository = AuthRepository()

    private var sesionActiva by mutableStateOf(authRepository.obtenerUsuarioActual() != null)

    val usuario: UsuarioSesion?
        get() {
            if (!sesionActiva) return null
            val actual = authRepository.obtenerUsuarioActual() ?: return null
            val editado = usuarioEditado
            return if (editado != null && correoOriginalSesion == actual.correo) editado else actual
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

    // ----- Edición de datos -----
    fun actualizarDatosPerfil(
        nuevoNombre: String,
        nuevoCorreo: String,
        nuevoTelefono: String,
        nuevoTipoNegocio: String
    ) {
        val actual = usuario ?: return
        if (correoOriginalSesion == null) {
            correoOriginalSesion = authRepository.obtenerUsuarioActual()?.correo
        }
        usuarioEditado = actual.copy(
            nombre = nuevoNombre.trim(),
            correo = nuevoCorreo.trim(),
            telefono = nuevoTelefono.trim(),
            tipoNegocio = nuevoTipoNegocio.trim()
        )
    }

    // ----- Videos guardados -----
    val videosGuardados: List<Video>
        get() = GuardadosRepository.obtenerGuardados()

    /** Desmarcar un video lo elimina de la lista de guardados. */
    fun quitarGuardado(videoId: Int) {
        GuardadosRepository.quitar(videoId)
    }

    /** Cierra la sesión y borra los videos guardados. */
    fun cerrarSesion() {
        authRepository.cerrarSesion()
        GuardadosRepository.limpiar()
        correoOriginalSesion = null
        usuarioEditado = null
        _fotoPerfilUri.value = null
        sesionActiva = false
    }

    val fotoPerfilUri: StateFlow<String?> = _fotoPerfilUri.asStateFlow()

    fun actualizarFotoPerfil(uriString: String?) {
        _fotoPerfilUri.value = uriString
    }
}