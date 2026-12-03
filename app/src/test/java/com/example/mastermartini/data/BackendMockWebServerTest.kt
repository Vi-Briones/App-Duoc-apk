package com.example.mastermartini.data

import android.content.ContentResolver
import android.database.Cursor
import android.net.Uri
import com.example.mastermartini.data.remoto.ApiCliente
import com.example.mastermartini.data.remoto.ApiConfig
import io.mockk.every
import io.mockk.mockk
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
import java.io.ByteArrayInputStream

/**
 * Conexión con los microservicios (Retrofit + OkHttp) contra un servidor falso (MockWebServer):
 * rutas, token JWT, cuerpos JSON y subida del video a S3.
 */
class BackendMockWebServerTest {

    private lateinit var servidor: MockWebServer

    @Before
    fun iniciar() {
        servidor = MockWebServer()
        servidor.start()
        ApiCliente.usarUrlBase(servidor.url("/").toString())
        ApiCliente.token = null
    }

    @After
    fun terminar() {
        ApiCliente.token = null
        ApiCliente.usarUrlBase(ApiConfig.URL_BASE)
        servidor.shutdown()
    }

    private fun json(codigo: Int = 200, cuerpo: String = "") =
        MockResponse().setResponseCode(codigo).setHeader("Content-Type", "application/json").setBody(cuerpo)

    @Test
    fun loginGuardaElTokenYReconoceAlAdministrador() = runTest {
        val repo = AuthRepository()

        // Contraseña incorrecta: no guarda token
        servidor.enqueue(json(401, """{"message":"Credenciales inválidas"}"""))
        assertEquals(ResultadoAuth.CredencialesInvalidas, repo.login("admin@mm.cl", "mala"))
        assertNull(ApiCliente.token)
        servidor.takeRequest()

        // Login correcto: guarda el JWT y lo usa para pedir el perfil
        servidor.enqueue(json(200, """{"token":"jwt-de-prueba"}"""))
        servidor.enqueue(json(200, """{"nombre":"Vicente B","email":"admin@mm.cl","telefono":null,"tipoNegocio":null,"role":"ADMINISTRADOR"}"""))
        assertEquals(ResultadoAuth.Ok, repo.login(" admin@mm.cl ", "clave1"))

        val pedidoLogin = servidor.takeRequest()
        assertEquals("/auth/login", pedidoLogin.path)
        assertEquals("""{"email":"admin@mm.cl","password":"clave1"}""", pedidoLogin.body.readUtf8())
        val pedidoPerfil = servidor.takeRequest()
        assertEquals("/api/v1/usuarios/me", pedidoPerfil.path)
        assertEquals("Bearer jwt-de-prueba", pedidoPerfil.getHeader("Authorization"))
        assertEquals(Rol.ADMINISTRADOR, repo.obtenerUsuarioActual()!!.rol)

        repo.cerrarSesion()
        assertNull(ApiCliente.token)
    }

    @Test
    fun administradorPublicaUnVideoEnS3SinEnviarleElToken() = runTest {
        val video = mockk<Uri>()
        val contenido = mockk<ContentResolver>()
        every { contenido.getType(video) } returns "video/mp4"
        every { contenido.openInputStream(any()) } answers { ByteArrayInputStream(ByteArray(4) { 1 }) }
        val cursor = mockk<Cursor>(relaxed = true)
        every { cursor.moveToFirst() } returns true
        every { cursor.isNull(0) } returns false
        every { cursor.getLong(0) } returns 4L
        every { contenido.query(any(), any(), any(), any(), any()) } returns cursor

        servidor.enqueue(
            json(200, """{"urlSubida":"${servidor.url("/s3/videos/a.mp4?X-Amz-Signature=xyz")}","contentType":"video/mp4","key":"videos/a.mp4"}""")
        )
        servidor.enqueue(MockResponse().setResponseCode(200)) // PUT a S3
        servidor.enqueue(
            json(201, """{"id":10,"titulo":"Flan casero","categoria":"Postres y flanes",
                "urlVideo":"https://s3/a.mp4?X-Amz-Signature=abc","miniaturaPredeterminada":"crema","vistas":0}""")
        )
        ApiCliente.token = "jwt-admin"

        val avances = mutableListOf<Float>()
        val datos = CatalogoVideosRepository.DatosVideo("Flan casero", "Paso a paso", "Postres y flanes", null, null)
        val creado = CatalogoVideosRepository.publicar(contenido, datos, video) { avances += it }

        assertEquals(10L, creado.id)
        assertEquals(1f, avances.last())
        assertEquals(creado, CatalogoVideosRepository.obtenerPorId(10))

        val pedirUrl = servidor.takeRequest()
        assertEquals("/api/admin/videos/url-subida", pedirUrl.path)
        assertEquals("Bearer jwt-admin", pedirUrl.getHeader("Authorization"))
        val putS3 = servidor.takeRequest()
        assertEquals("PUT", putS3.method)
        assertTrue(putS3.path!!.contains("X-Amz-Signature=xyz")) // la firma llega intacta
        assertNull("S3 no debe recibir el token", putS3.getHeader("Authorization"))
        val registro = servidor.takeRequest().body.readUtf8()
        assertTrue(registro.contains("\"videoKey\":\"videos/a.mp4\""))
        assertTrue(registro.contains("\"categoria\":\"Postres y flanes\""))
        assertFalse(registro.contains("miniaturaKey"))
    }
}
