package com.example.mastermartini.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mastermartini.data.local.BaseDatosApp
import com.example.mastermartini.data.local.VideoDao
import com.example.mastermartini.data.local.VideoEntidad
import com.example.mastermartini.data.remoto.ApiCliente
import com.example.mastermartini.data.remoto.ApiCliente.exigirExito
import com.example.mastermartini.data.remoto.ApiException
import com.example.mastermartini.data.remoto.UrlSubidaPeticion
import com.example.mastermartini.data.remoto.VideoPeticion
import com.example.mastermartini.data.remoto.VideoRespuesta
import com.example.mastermartini.model.MiniaturaCatalogo
import com.example.mastermartini.model.MiniaturaPredeterminada
import com.example.mastermartini.model.VideoCatalogo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Catálogo de videos del backend (contenido-service, a través del Gateway, con Retrofit).
 * La última lista recibida se guarda en Room: al abrir la app se muestra al instante
 * y, si no hay internet, se ven los videos guardados con un aviso.
 */
object CatalogoVideosRepository {

    private const val VIGENCIA_URL_MS = 50L * 60 * 1000

    private val videos = mutableStateListOf<VideoCatalogo>()

    var cargando by mutableStateOf(false)
        private set

    /** Mensaje de error de la última carga, o null si salió bien. */
    var error by mutableStateOf<String?>(null)
        private set

    /** Caché local (Room). Null hasta que MainActivity llama a [iniciar]. */
    private var dao: VideoDao? = null

    /** Se llama una vez al abrir la app para conectar el caché de Room. */
    fun iniciar(context: Context) {
        if (dao == null) dao = BaseDatosApp.obtener(context).videoDao()
    }

    fun obtenerVideos(): List<VideoCatalogo> = videos

    fun obtenerPorId(id: Long): VideoCatalogo? = videos.find { it.id == id }

    /** GET /api/videos: trae el catálogo con URLs nuevas (y lo guarda en Room). */
    suspend fun recargar() {
        cargando = true
        try {
            // Primero lo guardado en el teléfono, para no mostrar la pantalla vacía mientras carga
            if (videos.isEmpty()) {
                val guardados = leerCache()
                if (guardados.isNotEmpty()) videos.addAll(guardados)
            }
            val nuevos = ApiCliente.llamar { listarVideos() }.map { aVideo(it) }
            videos.clear()
            videos.addAll(nuevos)
            error = null
            guardarCache()
        } catch (e: ApiException) {
            error = if (videos.isNotEmpty() && !e.sesionExpirada) {
                "${e.message} Mostrando los videos guardados en el teléfono."
            } else {
                e.message
            }
        } finally {
            cargando = false
        }
    }

    /** GET /api/videos/{id}: renueva la URL de un video (por ejemplo, si venció). */
    suspend fun refrescar(id: Long): VideoCatalogo {
        val video = aVideo(ApiCliente.llamar { obtenerVideo(id) })
        reemplazar(video)
        return video
    }

    /** Suma una vista; si falla no interrumpe la reproducción. */
    suspend fun registrarVista(id: Long) {
        runCatching { ApiCliente.llamar { registrarVista(id).exigirExito() } }
    }

    // ---------- Administrador ----------

    /** Datos del formulario de publicación. */
    data class DatosVideo(
        val titulo: String,
        val descripcion: String,
        val categoria: String,
        /** Imagen de la app elegida (si no hay foto de la galería). */
        val miniaturaPredeterminada: MiniaturaPredeterminada?,
        /** Foto de la galería, o null. */
        val fotoGaleria: Uri?,
        /** Al editar: false si el administrador no tocó la miniatura (se mantiene la actual). */
        val incluirMiniatura: Boolean = true
    )

    /**
     * Publica un video nuevo: sube el MP4 (y la foto, si hay) directo a S3 con URLs
     * prefirmadas y luego lo registra en el backend. [alAvanzar] va de 0 a 1 con datos reales.
     */
    suspend fun publicar(
        resolver: ContentResolver,
        datos: DatosVideo,
        video: Uri,
        alAvanzar: (Float) -> Unit
    ): VideoCatalogo {
        val videoKey = subir(resolver, video, "VIDEO", alAvanzar)
        val cuerpo = conMiniatura(resolver, datos, VideoPeticion(datos.titulo, datos.descripcion, datos.categoria, videoKey))
        val creado = aVideo(ApiCliente.llamar { crearVideo(cuerpo) })
        reemplazar(creado)
        return creado
    }

    /** Edita los datos de un video; si [videoNuevo] no es null, reemplaza también el archivo. */
    suspend fun actualizar(
        resolver: ContentResolver,
        id: Long,
        datos: DatosVideo,
        videoNuevo: Uri?,
        alAvanzar: (Float) -> Unit
    ): VideoCatalogo {
        val videoKey = videoNuevo?.let { subir(resolver, it, "VIDEO", alAvanzar) }
        val cuerpo = conMiniatura(resolver, datos, VideoPeticion(datos.titulo, datos.descripcion, datos.categoria, videoKey))
        val editado = aVideo(ApiCliente.llamar { editarVideo(id, cuerpo) })
        reemplazar(editado)
        return editado
    }

    /** Quita el video del catálogo (el archivo queda en S3). */
    suspend fun quitar(id: Long) {
        ApiCliente.llamar { quitarVideo(id).exigirExito() }
        videos.removeAll { it.id == id }
        runCatching { dao?.borrar(id) }
    }

    /** Video más visto para el panel, o null si aún no hay videos. */
    suspend fun masVisto(): VideoCatalogo? {
        val respuesta = ApiCliente.llamar { masVisto().exigirExito() }
        return respuesta.body()?.let { aVideo(it) }
    }

    // ---------- Apoyo ----------

    /** Completa la petición con la miniatura elegida (foto subida a S3 o imagen de la app). */
    private suspend fun conMiniatura(resolver: ContentResolver, datos: DatosVideo, peticion: VideoPeticion): VideoPeticion {
        if (!datos.incluirMiniatura) return peticion
        val foto = datos.fotoGaleria
        return if (foto != null) {
            peticion.copy(miniaturaKey = subir(resolver, foto, "MINIATURA") {})
        } else {
            peticion.copy(
                miniaturaPredeterminada = (datos.miniaturaPredeterminada ?: MiniaturaPredeterminada.CHOCOLATE).clave
            )
        }
    }

    /** Pide la URL de subida, sube el archivo a S3 y devuelve su key. */
    private suspend fun subir(resolver: ContentResolver, archivo: Uri, tipo: String, alAvanzar: (Float) -> Unit): String {
        val contentType = withContext(Dispatchers.IO) { resolver.getType(archivo) }?.lowercase()
        when {
            tipo == "VIDEO" && contentType != "video/mp4" ->
                throw ApiException(-1, "El video debe estar en formato MP4.")
            tipo == "MINIATURA" && contentType !in setOf("image/jpeg", "image/png", "image/webp") ->
                throw ApiException(-1, "La foto debe ser JPG, PNG o WEBP.")
        }
        val pedido = ApiCliente.llamar { pedirUrlSubida(UrlSubidaPeticion(tipo, contentType)) }
        ApiCliente.subirArchivo(
            urlFirmada = pedido.urlSubida,
            contentType = pedido.contentType,
            resolver = resolver,
            archivo = archivo,
            bytesTotales = tamano(resolver, archivo),
            alAvanzar = alAvanzar
        )
        return pedido.key
    }

    private suspend fun tamano(resolver: ContentResolver, archivo: Uri): Long = withContext(Dispatchers.IO) {
        resolver.query(archivo, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else -1L
        } ?: -1L
    }

    private suspend fun reemplazar(video: VideoCatalogo) {
        val i = videos.indexOfFirst { it.id == video.id }
        if (i >= 0) videos[i] = video else videos.add(0, video)
        guardarCache()
    }

    private fun aVideo(json: VideoRespuesta): VideoCatalogo {
        val urlMiniatura = json.urlMiniatura?.takeUnless { it.isBlank() }
        val predeterminada = MiniaturaPredeterminada.deClave(json.miniaturaPredeterminada)
        val miniatura = when {
            urlMiniatura != null -> MiniaturaCatalogo.Remota(urlMiniatura)
            predeterminada != null -> MiniaturaCatalogo.Recurso(predeterminada.drawable)
            else -> MiniaturaCatalogo.Recurso(MiniaturaPredeterminada.CHOCOLATE.drawable)
        }
        // El servidor firma por 60 minutos; se renueva antes, a los 50 (sin depender del reloj del teléfono
        // contra el del servidor ni de java.time, que no existe en Android 7).
        val expira = System.currentTimeMillis() + VIGENCIA_URL_MS
        return VideoCatalogo(
            id = json.id,
            titulo = json.titulo.orEmpty(),
            descripcion = json.descripcion.orEmpty(),
            categoria = json.categoria.orEmpty(),
            url = json.urlVideo ?: throw ApiException(-1, "El servidor no entregó el enlace del video."),
            miniatura = miniatura,
            vistas = json.vistas ?: 0,
            urlExpiraEnMs = expira
        )
    }

    // ---------- Caché (Room) ----------

    private suspend fun leerCache(): List<VideoCatalogo> =
        runCatching { dao?.obtenerTodos().orEmpty().map { desdeEntidad(it) } }.getOrDefault(emptyList())

    /** Guarda la lista actual en Room; si falla, la app sigue funcionando sin caché. */
    private suspend fun guardarCache() {
        val copia = videos.toList()
        runCatching { dao?.reemplazarTodo(copia.mapIndexed { i, v -> aEntidad(v, i) }) }
    }

    private fun aEntidad(video: VideoCatalogo, orden: Int): VideoEntidad {
        val miniatura = video.miniatura
        return VideoEntidad(
            id = video.id,
            titulo = video.titulo,
            descripcion = video.descripcion,
            categoria = video.categoria,
            urlVideo = video.url,
            urlMiniatura = (miniatura as? MiniaturaCatalogo.Remota)?.url,
            miniaturaPredeterminada = (miniatura as? MiniaturaCatalogo.Recurso)
                ?.let { MiniaturaPredeterminada.deDrawable(it.id)?.clave },
            vistas = video.vistas,
            urlExpiraEnMs = video.urlExpiraEnMs,
            orden = orden
        )
    }

    private fun desdeEntidad(e: VideoEntidad): VideoCatalogo = VideoCatalogo(
        id = e.id,
        titulo = e.titulo,
        descripcion = e.descripcion,
        categoria = e.categoria,
        url = e.urlVideo,
        miniatura = when {
            e.urlMiniatura != null -> MiniaturaCatalogo.Remota(e.urlMiniatura)
            else -> MiniaturaCatalogo.Recurso(
                (MiniaturaPredeterminada.deClave(e.miniaturaPredeterminada) ?: MiniaturaPredeterminada.CHOCOLATE).drawable
            )
        },
        vistas = e.vistas,
        urlExpiraEnMs = e.urlExpiraEnMs
    )
}
