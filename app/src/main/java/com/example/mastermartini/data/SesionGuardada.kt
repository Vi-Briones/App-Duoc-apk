package com.example.mastermartini.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.core.content.edit
import org.json.JSONObject

/**
 * Guarda la sesión en el almacenamiento privado de la app para no pedir el login cada vez
 * que se abre. Solo se restaura si el token JWT aún no vence (el servidor lo entrega por 1 hora).
 * No se guarda la contraseña.
 */
object SesionGuardada {

    private const val ARCHIVO = "mm_sesion"
    private const val TOKEN = "token"
    private const val NOMBRE = "nombre"
    private const val CORREO = "correo"
    private const val TELEFONO = "telefono"
    private const val NEGOCIO = "tipoNegocio"
    private const val ROL = "rol"

    /** Margen para no restaurar un token que vence en segundos. */
    private const val MARGEN_MS = 60_000L

    private var prefs: SharedPreferences? = null

    fun iniciar(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    }

    fun guardar(token: String, usuario: UsuarioSesion) {
        prefs?.edit {
            putString(TOKEN, token)
            putString(NOMBRE, usuario.nombre)
            putString(CORREO, usuario.correo)
            putString(TELEFONO, usuario.telefono)
            putString(NEGOCIO, usuario.tipoNegocio)
            putString(ROL, usuario.rol.name)
        }
    }

    /** Token y usuario guardados, o null si no hay sesión o el token ya venció. */
    fun leer(ahoraMs: Long = System.currentTimeMillis()): Pair<String, UsuarioSesion>? {
        val p = prefs ?: return null
        val token = p.getString(TOKEN, null) ?: return null
        val vence = venceEnMs(token)
        if (vence == null || vence - MARGEN_MS <= ahoraMs) {
            borrar()
            return null
        }
        val usuario = UsuarioSesion(
            nombre = p.getString(NOMBRE, "").orEmpty(),
            correo = p.getString(CORREO, "").orEmpty(),
            telefono = p.getString(TELEFONO, "").orEmpty(),
            tipoNegocio = p.getString(NEGOCIO, "").orEmpty(),
            rol = runCatching { Rol.valueOf(p.getString(ROL, "").orEmpty()) }.getOrDefault(Rol.CLIENTE)
        )
        return token to usuario
    }

    fun borrar() {
        prefs?.edit { clear() }
    }

    /** Claim "exp" del JWT (segundos) convertido a milisegundos. */
    private fun venceEnMs(token: String): Long? = runCatching {
        val payload = String(
            Base64.decode(token.split(".")[1], Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
        )
        JSONObject(payload).getLong("exp") * 1000
    }.getOrNull()
}
