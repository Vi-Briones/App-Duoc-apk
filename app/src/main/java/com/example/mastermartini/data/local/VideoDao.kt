package com.example.mastermartini.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction

/** Consultas del caché del catálogo. */
@Dao
interface VideoDao {

    @Query("SELECT * FROM video_catalogo ORDER BY orden ASC")
    suspend fun obtenerTodos(): List<VideoEntidad>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(videos: List<VideoEntidad>)

    @Query("DELETE FROM video_catalogo")
    suspend fun borrarTodos()

    @Query("DELETE FROM video_catalogo WHERE id = :id")
    suspend fun borrar(id: Long)

    /** Reemplaza el caché completo por la lista recién recibida del servidor. */
    @Transaction
    suspend fun reemplazarTodo(videos: List<VideoEntidad>) {
        borrarTodos()
        guardar(videos)
    }
}
