package com.example.mastermartini.data.remoto

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Endpoints del backend, todos a través del API Gateway (Retrofit).
 * El token JWT lo agrega ApiCliente en cada llamada.
 */
interface ApiServicio {

    // ---------- identidad-service ----------

    @POST("auth/login")
    suspend fun login(@Body peticion: LoginPeticion): LoginRespuesta

    @POST("auth/register/cliente")
    suspend fun registrarCliente(@Body peticion: RegistroPeticion): Response<ResponseBody>

    @GET("api/v1/usuarios/me")
    suspend fun miPerfil(): PerfilRespuesta

    // ---------- contenido-service: cliente ----------

    @GET("api/videos")
    suspend fun listarVideos(): List<VideoRespuesta>

    @GET("api/videos/{id}")
    suspend fun obtenerVideo(@Path("id") id: Long): VideoRespuesta

    @POST("api/videos/{id}/vistas")
    suspend fun registrarVista(@Path("id") id: Long): Response<ResponseBody>

    // ---------- contenido-service: administrador ----------

    @POST("api/admin/videos/url-subida")
    suspend fun pedirUrlSubida(@Body peticion: UrlSubidaPeticion): UrlSubidaRespuesta

    @POST("api/admin/videos")
    suspend fun crearVideo(@Body peticion: VideoPeticion): VideoRespuesta

    @PATCH("api/admin/videos/{id}")
    suspend fun editarVideo(@Path("id") id: Long, @Body peticion: VideoPeticion): VideoRespuesta

    @DELETE("api/admin/videos/{id}")
    suspend fun quitarVideo(@Path("id") id: Long): Response<ResponseBody>

    /** 204 sin cuerpo si aún no hay videos: por eso devuelve Response. */
    @GET("api/admin/videos/mas-visto")
    suspend fun masVisto(): Response<VideoRespuesta>
}
