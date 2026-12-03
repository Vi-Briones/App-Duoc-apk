package com.example.mastermartini.data

import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.mastermartini.data.remoto.ApiCliente
import com.example.mastermartini.data.remoto.ApiCliente.exigirExito
import com.example.mastermartini.data.remoto.ApiException
import com.example.mastermartini.data.remoto.LoginPeticion
import com.example.mastermartini.data.remoto.RegistroPeticion
import kotlinx.coroutines.delay
import org.json.JSONObject

/** Tipo de cuenta: define qué parte de la app se muestra después del login. */
enum class Rol { CLIENTE, ADMINISTRADOR }

/** Datos del usuario que se muestran en el perfil. */
data class UsuarioSesion(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val tipoNegocio: String,
    val rol: Rol = Rol.CLIENTE
)

/** Resultado de iniciar sesión o registrarse, para mostrar el mensaje correcto. */
sealed interface ResultadoAuth {
    data object Ok : ResultadoAuth
    data object CredencialesInvalidas : ResultadoAuth
    data class Error(val mensaje: String) : ResultadoAuth
}

/**
 * Sesión con el backend (identidad-service, a través del Gateway).
 * La sesión se guarda en el teléfono (SesionGuardada) mientras el token JWT no venza,
 * así no hay que iniciar sesión cada vez que se abre la app.
 */
class AuthRepository {

    companion object {
        /** Usuario con sesión iniciada (estado observable por las pantallas). */
        var usuarioActual by mutableStateOf<UsuarioSesion?>(null)
            private set

        /** Al abrir la app: recupera la sesión guardada si el token sigue vigente. */
        fun restaurarSesion() {
            val (token, usuario) = SesionGuardada.leer() ?: return
            ApiCliente.token = token
            usuarioActual = usuario
            GuardadosRepository.cargarDe(usuario.correo)
            ProgresoCursosRepository.cargarDe(usuario.correo)
            AsistenciaEventosRepository.cargarDe(usuario.correo)
        }
    }

    suspend fun login(email: String, pass: String): ResultadoAuth = try {
        val respuesta = ApiCliente.llamar { login(LoginPeticion(email.trim(), pass)) }
        ApiCliente.token = respuesta.token
            ?: throw ApiException(-1, "El servidor no entregó la sesión. Inténtalo de nuevo.")
        val usuario = leerPerfil()
        usuarioActual = usuario
        SesionGuardada.guardar(ApiCliente.token!!, usuario)
        GuardadosRepository.cargarDe(usuario.correo)
        ProgresoCursosRepository.cargarDe(usuario.correo)
        AsistenciaEventosRepository.cargarDe(usuario.correo)
        ResultadoAuth.Ok
    } catch (e: ApiException) {
        ApiCliente.token = null
        usuarioActual = null
        if (e.codigo == 401) ResultadoAuth.CredencialesInvalidas else ResultadoAuth.Error(e.message.orEmpty())
    }

    suspend fun register(
        nombre: String,
        correo: String,
        telefono: String,
        tipoNegocio: String,
        pass: String
    ): ResultadoAuth = try {
        ApiCliente.llamar {
            registrarCliente(
                RegistroPeticion(
                    nombre = nombre.trim(),
                    email = correo.trim(),
                    telefono = telefono.trim(),
                    tipoNegocio = tipoNegocio,
                    password = pass
                )
            ).exigirExito()
        }
        ResultadoAuth.Ok
    } catch (e: ApiException) {
        ResultadoAuth.Error(e.message.orEmpty())
    }

    /** Simula el envío del correo de recuperación (el backend aún no lo ofrece). */
    suspend fun enviarRecuperacion(correo: String): Boolean {
        delay(1500)
        return true
    }

    /** Usuario con sesión iniciada, o null si no hay sesión. */
    fun obtenerUsuarioActual(): UsuarioSesion? = usuarioActual

    /** Se llama al apretar "Cerrar sesión" o cuando el token vence. */
    fun cerrarSesion() {
        ApiCliente.token = null
        usuarioActual = null
        SesionGuardada.borrar()
        ProgresoCursosRepository.limpiar()
        AsistenciaEventosRepository.limpiar()
    }

    /** GET /api/v1/usuarios/me: nombre, teléfono, tipo de negocio y rol desde el servidor. */
    private suspend fun leerPerfil(): UsuarioSesion {
        val perfil = ApiCliente.llamar { miPerfil() }
        val rol = if (perfil.role == "ADMINISTRADOR" || rolDelToken() == "ADMINISTRADOR") {
            Rol.ADMINISTRADOR
        } else {
            Rol.CLIENTE
        }
        return UsuarioSesion(
            nombre = perfil.nombre.orEmpty(),
            correo = perfil.email.orEmpty(),
            telefono = perfil.telefono.orEmpty(),
            tipoNegocio = perfil.tipoNegocio.orEmpty(),
            rol = rol
        )
    }

    /** Lee el claim "role" del JWT (solo para decidir pantallas; el servidor valida todo). */
    private fun rolDelToken(): String? = runCatching {
        val partes = ApiCliente.token!!.split(".")
        val payload = String(Base64.decode(partes[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP))
        JSONObject(payload).optString("role")
    }.getOrNull()
}
