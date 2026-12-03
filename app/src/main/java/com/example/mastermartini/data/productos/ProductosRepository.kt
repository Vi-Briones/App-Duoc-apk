package com.example.mastermartini.data.productos

import com.example.mastermartini.data.local.ProductoDao
import com.example.mastermartini.data.local.ProductoEntidad
import com.google.gson.JsonParseException
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

/** Cliente Retrofit propio de Open Food Facts (separado del backend de Master Martini). */
object OpenFoodFactsCliente {
    val servicio: OpenFoodFactsServicio by lazy {
        val http = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            // Open Food Facts pide identificar la app que consulta
            .addInterceptor { cadena ->
                cadena.proceed(
                    cadena.request().newBuilder()
                        .header("User-Agent", "MasterMartiniApp/1.0 (Android; proyecto academico)")
                        .build()
                )
            }
            .build()
        Retrofit.Builder()
            .baseUrl(OpenFoodFactsServicio.URL_BASE)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenFoodFactsServicio::class.java)
    }
}

/** Lista de productos y de dónde salió. */
data class ResultadoProductos(
    val productos: List<ProductoInfo>,
    /** true si la API no respondió y se muestran los guardados en el teléfono. */
    val desdeCache: Boolean
)

/** No hay datos que mostrar (ni de la API ni guardados). */
class ProductosNoDisponiblesException(mensaje: String) : Exception(mensaje)

/**
 * Productos Master Martini desde Open Food Facts, con copia en Room para cuando la API
 * no responde o limita las consultas (es un servicio comunitario gratuito).
 */
class ProductosRepository(
    private val servicio: OpenFoodFactsServicio,
    private val dao: ProductoDao?
) {

    suspend fun obtener(): ResultadoProductos {
        val guardados = leerGuardados()

        // 1) Una sola búsqueda por marca (devuelve todos los productos de una vez).
        val deBusqueda = llamarApi { servicio.buscar().products }
            ?.mapNotNull { TraductorProductos.desdeApi(it) }

        // 2) Si el buscador no respondió (a veces da 503/429), se piden por código de barras
        //    solo los productos que aún no están guardados, uno a uno.
        val conocidos = (deBusqueda.orEmpty() + guardados).map { it.codigo }.toSet()
        val porCodigo = porCodigos(CODIGOS_CONOCIDOS.filterNot { it in conocidos })

        val nuevos = (deBusqueda.orEmpty() + porCodigo).distinctBy { it.codigo }
        val huboRespuesta = deBusqueda != null || porCodigo.isNotEmpty()

        // 3) Se guardan sin borrar los anteriores: la lista del teléfono nunca pierde productos.
        if (nuevos.isNotEmpty()) runCatching { dao?.guardar(nuevos.map { aEntidad(it) }) }

        // 4) Se guardan todos, pero solo se muestran los que traen ingredientes o alérgenos:
        //    una ficha con solo nombre y foto no orienta al cliente. Si Open Food Facts
        //    completa un producto más adelante, aparece solo.
        val todos = (nuevos + guardados).distinctBy { it.codigo }
            .filter { TraductorProductos.tieneInformacion(it) }
            .sortedBy { TraductorProductos.normalizar(it.nombre) }
        if (todos.isNotEmpty()) return ResultadoProductos(todos, desdeCache = !huboRespuesta)

        throw ProductosNoDisponiblesException(
            if (!huboRespuesta) "No pudimos conectarnos con Open Food Facts. Revisa tu internet e inténtalo de nuevo."
            else "Open Food Facts no tiene fichas de productos Master Martini con ingredientes o alérgenos en este momento."
        )
    }

    private suspend fun leerGuardados(): List<ProductoInfo> =
        runCatching { dao?.obtenerTodos().orEmpty().map { desdeEntidad(it) } }.getOrDefault(emptyList())

    /**
     * Pide los códigos de a uno, con una pausa corta. Si la API rechaza uno (límite de
     * consultas), se detiene: lo que falte se completa la próxima vez.
     */
    private suspend fun porCodigos(codigos: List<String>): List<ProductoInfo> {
        val encontrados = mutableListOf<ProductoInfo>()
        for (codigo in codigos) {
            val respuesta = llamarApi { servicio.producto(codigo) } ?: break
            val producto = respuesta.product?.takeIf { respuesta.status == 1 } ?: continue
            TraductorProductos.desdeApi(if (producto.code.isNullOrBlank()) producto.copy(code = codigo) else producto)
                ?.let { encontrados += it }
            delay(PAUSA_ENTRE_CODIGOS_MS)
        }
        return encontrados
    }

    /** Ejecuta una llamada a la API; null si falla la red, el servidor o el JSON. */
    private suspend fun <T> llamarApi(llamada: suspend () -> T): T? = try {
        llamada()
    } catch (e: IOException) {
        null
    } catch (e: HttpException) {
        null
    } catch (e: JsonParseException) {
        null
    } catch (e: IllegalStateException) {
        // Gson: el JSON no tiene la forma esperada
        null
    }

    // ---------- Room: las listas se guardan como texto separado por "|" ----------

    private fun aEntidad(p: ProductoInfo) = ProductoEntidad(
        codigo = p.codigo,
        nombre = p.nombre,
        linea = p.linea,
        cantidad = p.cantidad,
        imagenUrl = p.imagenUrl,
        imagenChicaUrl = p.imagenChicaUrl,
        alergenos = p.alergenos.joinToString(SEPARADOR),
        trazas = p.trazas.joinToString(SEPARADOR),
        nutriscore = p.nutriscore,
        ingredientes = p.ingredientes
    )

    private fun desdeEntidad(e: ProductoEntidad) = ProductoInfo(
        codigo = e.codigo,
        nombre = e.nombre,
        linea = e.linea,
        cantidad = e.cantidad,
        imagenUrl = e.imagenUrl,
        imagenChicaUrl = e.imagenChicaUrl,
        alergenos = lista(e.alergenos),
        trazas = lista(e.trazas),
        nutriscore = e.nutriscore,
        ingredientes = e.ingredientes
    )

    private fun lista(texto: String): List<String> = texto.split(SEPARADOR).filter { it.isNotBlank() }

    companion object {
        private const val SEPARADOR = "|"
        private const val PAUSA_ENTRE_CODIGOS_MS = 300L

        /** Códigos de barras registrados con la marca Master Martini en Open Food Facts. */
        val CODIGOS_CONOCIDOS = listOf(
            "8003180907956", "8003180906478", "8003180903736", "8003180003443", "7804652020248",
            "8003180908724", "8003180907444", "8003180022420", "8003180903750", "8003180904993",
            "8003180907406", "8003180907505", "8003180907376", "8003180906249", "8003180022000",
            "8003180001425", "8003180908960", "8003180907383", "8003180020952", "8003180908311",
            "8003180003382", "8003180026213", "8003180025629", "8003180044040", "7898751470011"
        )
    }
}
