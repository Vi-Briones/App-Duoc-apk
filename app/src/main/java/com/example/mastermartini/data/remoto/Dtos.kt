package com.example.mastermartini.data.remoto

/*
 * Objetos JSON que viajan entre la app y el backend (Retrofit + Gson los convierten solos).
 * Los campos de respuesta son nullables: si el servidor no manda uno, no se cae la app.
 * Gson omite los campos null al enviar, así que los opcionales no viajan si no se usan.
 */

// ---------- Identidad ----------

data class LoginPeticion(val email: String, val password: String)

data class LoginRespuesta(val token: String?)

data class RegistroPeticion(
    val nombre: String,
    val email: String,
    val telefono: String,
    val tipoNegocio: String,
    val password: String
)

data class PerfilRespuesta(
    val nombre: String?,
    val email: String?,
    val telefono: String?,
    val tipoNegocio: String?,
    val role: String?
)

// ---------- Videos ----------

data class VideoRespuesta(
    val id: Long,
    val titulo: String?,
    val descripcion: String?,
    val categoria: String?,
    val urlVideo: String?,
    val urlMiniatura: String?,
    val miniaturaPredeterminada: String?,
    val vistas: Long?
)

data class UrlSubidaPeticion(val tipo: String, val contentType: String?)

data class UrlSubidaRespuesta(val urlSubida: String, val contentType: String, val key: String)

/** Alta (POST) o edición (PATCH) de un video: en PATCH, lo que va null no se cambia. */
data class VideoPeticion(
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val videoKey: String? = null,
    val miniaturaKey: String? = null,
    val miniaturaPredeterminada: String? = null
)

/** Cuerpo de error del backend: { "message": "..." } en español. */
data class ErrorRespuesta(val message: String?)
