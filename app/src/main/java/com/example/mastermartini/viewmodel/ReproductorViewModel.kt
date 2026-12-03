package com.example.mastermartini.viewmodel

import android.app.Application
import android.net.Uri
import androidx.core.net.toUri
import androidx.annotation.OptIn
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.example.mastermartini.data.remoto.ApiException
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.datasource.HttpDataSource
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.model.VideoCatalogo

/**
 * ViewModel del reproductor.
 * El ExoPlayer vive aquí para que el video no se reinicie al girar la pantalla,
 * y se libera en onCleared() al salir.
 */
@OptIn(UnstableApi::class)
class ReproductorViewModel(application: Application) : AndroidViewModel(application) {

    // setEnableDecoderFallback: si un decodificador falla (pasa en emuladores), prueba otro
    val player: ExoPlayer = ExoPlayer.Builder(
        application,
        DefaultRenderersFactory(application).setEnableDecoderFallback(true)
    ).build()

    // ----- Estado que lee la pantalla -----
    /** Video del catálogo (URL prefirmada temporal). */
    var videoPrueba by mutableStateOf<VideoCatalogo?>(null)
        private set

    var cargando by mutableStateOf(true)
        private set

    var reproduciendo by mutableStateOf(false)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    /** Se puede reintentar si hay un video del catálogo cargado. */
    val puedeReintentar: Boolean
        get() = videoPrueba != null

    /** ¿El video actual está en "Mis videos guardados"? */
    val guardado: Boolean
        get() = videoPrueba?.let { GuardadosRepository.estaGuardado(it.id) } ?: false

    // Escucha lo que pasa en el reproductor para actualizar el estado
    private val listener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            cargando = playbackState == Player.STATE_BUFFERING
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            reproduciendo = isPlaying
        }

        override fun onPlayerError(error: PlaybackException) {
            this@ReproductorViewModel.error = mensajeDeError(error)
            cargando = false
            reproduciendo = false
        }
    }

    /** Traduce el error de Media3 a un mensaje claro en español. */
    private fun mensajeDeError(error: PlaybackException): String {
        // Busca el código HTTP en la cadena de causas (403 si el enlace temporal expiró)
        var causa: Throwable? = error
        while (causa != null) {
            if (causa is HttpDataSource.InvalidResponseCodeException &&
                (causa.responseCode == 403 || causa.responseCode == 401)
            ) {
                return "No pudimos cargar el video. El enlace expiró o ya no es válido."
            }
            causa = causa.cause
        }
        return "No pudimos cargar el video. El enlace pudo haber expirado o no hay conexión."
    }

    init {
        player.addListener(listener)
    }

    private fun reproducir(uri: Uri) {
        player.setMediaItem(MediaItem.fromUri(uri))
        player.prepare()            // carga el video
        player.playWhenReady = true // y lo reproduce apenas esté listo
    }

    /**
     * Carga un video del catálogo del backend (S3). Si su URL prefirmada está por vencer
     * o no está en memoria, pide una nueva al servidor antes de reproducir.
     */
    fun cargarVideoCatalogo(id: Long) {
        val enMemoria = CatalogoVideosRepository.obtenerPorId(id)
        // Ya está cargado (por ejemplo al girar): no hace nada
        if (enMemoria != null && videoPrueba?.id == id && player.mediaItemCount > 0) return
        videoPrueba = enMemoria
        error = null
        cargando = true
        viewModelScope.launch {
            val listo = if (enMemoria != null && enMemoria.urlExpiraEnMs > System.currentTimeMillis()) {
                enMemoria
            } else {
                try {
                    CatalogoVideosRepository.refrescar(id)
                } catch (e: ApiException) {
                    error = if (e.sinConexion) e.message else "Este video ya no está disponible."
                    cargando = false
                    return@launch
                }
            }
            videoPrueba = listo
            // toUri (Uri.parse) conserva el texto exacto: la firma ?X-Amz-... no se altera
            reproducir(listo.url.toUri())
            CatalogoVideosRepository.registrarVista(id)
        }
    }

    fun reintentar() {
        val remoto = videoPrueba
        if (remoto != null) {
            // El enlace pudo vencer: se pide uno nuevo al servidor y se vuelve a cargar.
            error = null
            cargando = true
            viewModelScope.launch {
                try {
                    val nuevo = CatalogoVideosRepository.refrescar(remoto.id)
                    videoPrueba = nuevo
                    reproducir(nuevo.url.toUri())
                } catch (e: ApiException) {
                    error = e.message
                    cargando = false
                }
            }
        }
    }

    fun alternarGuardado() {
        videoPrueba?.let { GuardadosRepository.alternar(it.id) }
    }

    fun pausar() {
        player.pause()
    }

    /** Botón grande de reproducir / pausar. */
    fun alternarReproduccion() {
        if (player.isPlaying) {
            player.pause()
        } else {
            if (player.playbackState == Player.STATE_ENDED) player.seekTo(0)
            player.play()
        }
    }

    /** Se llama cuando el usuario sale de la pantalla del reproductor. */
    override fun onCleared() {
        player.removeListener(listener)
        player.release()
        super.onCleared()
    }
}
