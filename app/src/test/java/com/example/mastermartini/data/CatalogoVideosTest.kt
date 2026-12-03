package com.example.mastermartini.data

import com.example.mastermartini.data.remoto.ApiCliente
import com.example.mastermartini.data.remoto.ApiConfig
import com.example.mastermartini.data.remoto.ApiException
import com.example.mastermartini.viewmodel.PerfilViewModel
import com.example.mastermartini.viewmodel.VideosViewModel
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Catálogo de videos en línea (contenido-service) contra un servidor falso (MockWebServer):
 * lo que ve el cliente, sus videos guardados, lo que hace el administrador y los mensajes de error.
 */
class CatalogoVideosTest {

    private lateinit var servidor: MockWebServer

    private val catalogo = """[
        {"id":1,"titulo":"Templado de chocolate","descripcion":"","categoria":"Chocolatería",
         "urlVideo":"https://s3/1.mp4?X-Amz-Signature=a","miniaturaPredeterminada":"chocolateria","vistas":5},
        {"id":2,"titulo":"Crema batida firme","descripcion":"","categoria":"Cremas",
         "urlVideo":"https://s3/2.mp4?X-Amz-Signature=b","miniaturaPredeterminada":"crema","vistas":2}
    ]"""

    @Before
    fun iniciar() {
        servidor = MockWebServer()
        servidor.start()
        ApiCliente.usarUrlBase(servidor.url("/").toString())
        ApiCliente.token = null
        GuardadosRepository.limpiar()
    }

    @After
    fun terminar() {
        ApiCliente.token = null
        ApiCliente.usarUrlBase(ApiConfig.URL_BASE)
        servidor.shutdown()
    }

    private fun json(codigo: Int = 200, cuerpo: String = "") =
        MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo)

    private suspend fun cargarCatalogo() {
        servidor.enqueue(json(200, catalogo))
        CatalogoVideosRepository.recargar()
        assertEquals("/api/videos", servidor.takeRequest().path)
    }

    @Test
    fun clienteVeElCatalogoYBuscaSinTildes() = runTest {
        cargarCatalogo()
        val vm = VideosViewModel()

        assertEquals(2, vm.videosFiltrados.size)
        assertNull(vm.errorCarga)

        vm.cambiarBusqueda("chocolateria") // sin tilde encuentra "Chocolatería"
        assertEquals(listOf(1L), vm.videosFiltrados.map { it.id })
        vm.cambiarBusqueda("CREMA")
        assertEquals(listOf(2L), vm.videosFiltrados.map { it.id })
        vm.cambiarBusqueda("hojaldre")
        assertTrue(vm.videosFiltrados.isEmpty())
    }

    @Test
    fun clienteGuardaYQuitaVideosDeSuPerfil() = runTest {
        cargarCatalogo()
        GuardadosRepository.cargarDe("ana@gmail.com")
        val vm = VideosViewModel()

        vm.alternarGuardado(1)
        vm.alternarGuardado(2)
        assertTrue(vm.estaGuardado(1))
        // El último guardado aparece primero en el perfil
        assertEquals(listOf(2L, 1L), GuardadosRepository.obtenerGuardados().map { it.id })

        vm.alternarGuardado(1) // tocar de nuevo lo quita
        assertFalse(vm.estaGuardado(1))
        assertEquals(listOf(2L), GuardadosRepository.obtenerGuardados().map { it.id })

        // En su perfil ve sus datos, sus videos guardados y las insignias de los cursos
        val auth = mockk<AuthRepository>(relaxed = true)
        every { auth.obtenerUsuarioActual() } returns UsuarioSesion("Ana Pérez", "ana@gmail.com", "+56 912345678", "Pastelería")
        val perfil = PerfilViewModel(auth)
        assertTrue(perfil.haySesion)
        assertEquals("AP", perfil.iniciales)
        assertEquals(listOf(2L), perfil.videosGuardados.map { it.id })
        assertEquals(5, perfil.logros.size)

        perfil.quitarGuardado(2)
        assertTrue(perfil.videosGuardados.isEmpty())

        perfil.cerrarSesion()
        assertFalse(perfil.haySesion)
        verify { auth.cerrarSesion() }
    }

    @Test
    fun administradorQuitaUnVideoYDesapareceDeLosGuardados() = runTest {
        cargarCatalogo()
        GuardadosRepository.cargarDe("ana@gmail.com")
        GuardadosRepository.alternar(2)
        ApiCliente.token = "jwt-admin"

        servidor.enqueue(MockResponse().setResponseCode(204))
        CatalogoVideosRepository.quitar(2)

        val pedido = servidor.takeRequest()
        assertEquals("DELETE", pedido.method)
        assertEquals("/api/admin/videos/2", pedido.path)
        assertEquals("Bearer jwt-admin", pedido.getHeader("Authorization"))
        assertNull(CatalogoVideosRepository.obtenerPorId(2))
        assertTrue(GuardadosRepository.obtenerGuardados().isEmpty())
    }

    @Test
    fun losErroresDelServidorSeMuestranEnEspanol() = runTest {
        suspend fun mensajeDe(respuesta: MockResponse): ApiException {
            servidor.enqueue(respuesta)
            return try {
                ApiCliente.llamar { listarVideos() }
                throw AssertionError("Se esperaba un error")
            } catch (e: ApiException) {
                e
            }
        }

        val vencida = mensajeDe(json(401, """{"message":"JWT expired"}"""))
        assertTrue(vencida.sesionExpirada)
        assertEquals("Tu sesión expiró. Vuelve a iniciar sesión.", vencida.message)

        assertEquals("No tienes permiso para hacer esto.", mensajeDe(json(403)).message)
        assertEquals(
            "El servidor está iniciando. Espera un momento e inténtalo de nuevo.",
            mensajeDe(json(503)).message
        )
        // Si el servidor explica el error, se muestra su mensaje
        assertEquals("El título es obligatorio", mensajeDe(json(400, """{"message":"El título es obligatorio"}""")).message)

        // Sin internet: el servidor no responde
        val apagado = MockWebServer().apply { start() }
        ApiCliente.usarUrlBase(apagado.url("/").toString())
        apagado.shutdown()
        val sinRed = try {
            ApiCliente.llamar { listarVideos() }
            null
        } catch (e: ApiException) {
            e
        }
        assertTrue(sinRed!!.sinConexion)
        assertEquals("No pudimos conectarnos con el servidor. Revisa tu conexión a internet.", sinRed.message)
    }
}
