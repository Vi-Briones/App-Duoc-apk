package com.example.mastermartini.data.remoto

import com.example.mastermartini.data.SesionGuardada
import android.content.ContentResolver
import android.net.Uri
import androidx.annotation.VisibleForTesting
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody
import okio.BufferedSink
import retrofit2.HttpException
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Dirección del backend: el API Gateway en AWS (su Elastic IP). No es un secreto. */
object ApiConfig {
    const val URL_BASE = "http://54.157.67.233:9090/"
    const val TIEMPO_CONEXION_S = 15L
    const val TIEMPO_LECTURA_S = 30L
}

/** Error de una llamada al backend, con un mensaje listo para mostrar en español. */
class ApiException(val codigo: Int, mensaje: String) : Exception(mensaje) {
    val sinConexion: Boolean get() = codigo == 0
    val sesionExpirada: Boolean get() = codigo == 401
}

/**
 * Cliente del backend con Retrofit + OkHttp.
 * - Un interceptor agrega "Authorization: Bearer <token>" a las llamadas al Gateway.
 * - [llamar] traduce los errores HTTP y de red a [ApiException] con mensajes en español.
 * - La subida a S3 usa otro OkHttpClient SIN el token (S3 rechaza la URL prefirmada si
 *   además llega un Authorization).
 */
object ApiCliente {

    /** Token JWT de la sesión actual (solo en memoria). */
    @Volatile
    var token: String? = null

    private val gson = Gson()

    private val clienteGateway: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(ApiConfig.TIEMPO_CONEXION_S, TimeUnit.SECONDS)
        .readTimeout(ApiConfig.TIEMPO_LECTURA_S, TimeUnit.SECONDS)
        .addInterceptor { cadena ->
            val peticion = cadena.request().newBuilder().header("Accept", "application/json")
            token?.let { peticion.header("Authorization", "Bearer $it") }
            cadena.proceed(peticion.build())
        }
        .build()

    private val clienteS3: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(ApiConfig.TIEMPO_CONEXION_S, TimeUnit.SECONDS)
        .writeTimeout(120, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private fun crearServicio(urlBase: String): ApiServicio = Retrofit.Builder()
        .baseUrl(urlBase)
        .client(clienteGateway)
        .addConverterFactory(GsonConverterFactory.create(gson))
        .build()
        .create(ApiServicio::class.java)

    @Volatile
    private var servicioActual: ApiServicio = crearServicio(ApiConfig.URL_BASE)

    /** Interfaz Retrofit con todos los endpoints. */
    val servicio: ApiServicio get() = servicioActual

    /** Solo para pruebas unitarias: apunta el cliente a un servidor falso (MockWebServer). */
    @VisibleForTesting
    fun usarUrlBase(urlBase: String) {
        servicioActual = crearServicio(urlBase)
    }

    /**
     * Ejecuta una llamada de Retrofit y convierte cualquier falla en [ApiException].
     * Ejemplo: `ApiCliente.llamar { listarVideos() }`
     */
    suspend fun <T> llamar(bloque: suspend ApiServicio.() -> T): T = try {
        servicio.bloque()
    } catch (e: HttpException) {
        throw errorHttp(e.code(), e.response()?.errorBody()?.string())
    } catch (e: IOException) {
        throw sinConexion()
    } catch (e: com.google.gson.JsonParseException) {
        throw respuestaInesperada()
    } catch (e: IllegalStateException) {
        // Gson lanza IllegalStateException cuando el JSON no tiene la forma esperada
        throw respuestaInesperada()
    }

    private fun respuestaInesperada() =
        ApiException(-1, "El servidor respondió algo inesperado. Inténtalo de nuevo.")

    /** Para endpoints que devuelven Response<...>: lanza [ApiException] si no fue 2xx. */
    fun <T> Response<T>.exigirExito(): Response<T> {
        if (!isSuccessful) throw errorHttp(code(), errorBody()?.string())
        return this
    }

    /**
     * Sube un archivo del teléfono directo a S3 con la URL prefirmada (PUT).
     * El Content-Type debe ser el mismo que se firmó; [alAvanzar] recibe un valor de 0 a 1 real.
     */
    suspend fun subirArchivo(
        urlFirmada: String,
        contentType: String,
        resolver: ContentResolver,
        archivo: Uri,
        bytesTotales: Long,
        alAvanzar: (Float) -> Unit
    ) = withContext(Dispatchers.IO) {
        val cuerpo = CuerpoConProgreso(contentType.toMediaType(), resolver, archivo, bytesTotales, alAvanzar)
        val peticion = Request.Builder().url(urlFirmada).put(cuerpo).build()
        try {
            clienteS3.newCall(peticion).execute().use { respuesta ->
                val codigo = respuesta.code
                if (codigo !in 200..299) {
                    throw ApiException(
                        codigo,
                        if (codigo == 403) "El permiso para subir venció. Inténtalo de nuevo."
                        else "No se pudo subir el archivo a S3 (código $codigo)."
                    )
                }
            }
            alAvanzar(1f)
        } catch (e: IOException) {
            throw ApiException(0, "Se cortó la conexión durante la subida. Revisa tu internet e inténtalo de nuevo.")
        }
    }

    /** Cuerpo de la subida: lee el archivo por partes e informa el avance real. */
    private class CuerpoConProgreso(
        private val tipo: MediaType,
        private val resolver: ContentResolver,
        private val archivo: Uri,
        private val bytesTotales: Long,
        private val alAvanzar: (Float) -> Unit
    ) : RequestBody() {
        override fun contentType(): MediaType = tipo
        override fun contentLength(): Long = bytesTotales

        override fun writeTo(sink: BufferedSink) {
            val entrada = resolver.openInputStream(archivo)
                ?: throw IOException("No se pudo leer el archivo elegido.")
            entrada.use { origen ->
                val buffer = ByteArray(256 * 1024)
                var enviados = 0L
                while (true) {
                    val leidos = origen.read(buffer)
                    if (leidos < 0) break
                    sink.write(buffer, 0, leidos)
                    enviados += leidos
                    if (bytesTotales > 0) alAvanzar((enviados.toFloat() / bytesTotales).coerceIn(0f, 1f))
                }
            }
        }
    }

    private fun sinConexion() =
        ApiException(0, "No pudimos conectarnos con el servidor. Revisa tu conexión a internet.")

    private fun errorHttp(codigo: Int, texto: String?): ApiException {
        // Token vencido o rechazado: la próxima vez que se abra la app pedirá el login
        if (codigo == 401 && token != null) SesionGuardada.borrar()
        val delServidor = texto?.let { runCatching { gson.fromJson(it, ErrorRespuesta::class.java)?.message }.getOrNull() }
            ?.takeIf { it.isNotBlank() }
        val mensaje = when (codigo) {
            401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
            403 -> "No tienes permiso para hacer esto."
            503 -> "El servidor está iniciando. Espera un momento e inténtalo de nuevo."
            else -> delServidor ?: "Ocurrió un error en el servidor (código $codigo)."
        }
        return ApiException(codigo, mensaje)
    }
}
