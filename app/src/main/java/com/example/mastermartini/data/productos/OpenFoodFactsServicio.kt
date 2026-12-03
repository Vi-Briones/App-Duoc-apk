package com.example.mastermartini.data.productos

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * API externa: Open Food Facts (base de datos abierta de productos alimenticios).
 * Es independiente del backend propio: otra URL, otro cliente Retrofit y sin token.
 * Documentación: https://openfoodfacts.github.io/openfoodfacts-server/api/
 */
interface OpenFoodFactsServicio {

    /** Búsqueda por texto; la app luego deja solo los productos cuya marca es Master Martini. */
    @GET("cgi/search.pl")
    suspend fun buscar(
        @Query("search_terms") terminos: String = "master martini",
        @Query("search_simple") simple: Int = 1,
        @Query("json") json: Int = 1,
        @Query("page_size") porPagina: Int = 100,
        @Query("fields") campos: String = CAMPOS
    ): RespuestaBusqueda

    /** Un producto por su código de barras (endpoint más estable que la búsqueda). */
    @GET("api/v2/product/{codigo}.json")
    suspend fun producto(
        @Path("codigo") codigo: String,
        @Query("fields") campos: String = CAMPOS
    ): RespuestaProducto

    companion object {
        const val URL_BASE = "https://world.openfoodfacts.org/"
        const val CAMPOS = "code,product_name,product_name_es,generic_name_es,brands,quantity," +
            "image_front_url,image_front_small_url,allergens_tags,traces_tags,nutriscore_grade," +
            "ingredients_text_es,ingredients_text"
    }
}

data class RespuestaBusqueda(
    val count: Int?,
    val products: List<ProductoOff>?
)

data class RespuestaProducto(
    /** 1 si existe el producto. */
    val status: Int?,
    val product: ProductoOff?
)

/** Producto tal como lo entrega Open Food Facts (los campos pueden venir vacíos). */
data class ProductoOff(
    val code: String?,
    @SerializedName("product_name") val productName: String?,
    @SerializedName("product_name_es") val productNameEs: String?,
    @SerializedName("generic_name_es") val genericNameEs: String?,
    val brands: String?,
    val quantity: String?,
    @SerializedName("image_front_url") val imageFrontUrl: String?,
    @SerializedName("image_front_small_url") val imageFrontSmallUrl: String?,
    @SerializedName("allergens_tags") val allergensTags: List<String>?,
    @SerializedName("traces_tags") val tracesTags: List<String>?,
    @SerializedName("nutriscore_grade") val nutriscoreGrade: String?,
    @SerializedName("ingredients_text_es") val ingredientsTextEs: String?,
    @SerializedName("ingredients_text") val ingredientsText: String?
)
