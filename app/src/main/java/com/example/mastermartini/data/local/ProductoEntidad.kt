package com.example.mastermartini.data.local

import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Transaction

/** Copia local (Room) de un producto de Open Food Facts, para verlo sin conexión. */
@Entity(tableName = "producto_info")
data class ProductoEntidad(
    @PrimaryKey val codigo: String,
    val nombre: String,
    val linea: String?,
    val cantidad: String?,
    val imagenUrl: String?,
    val imagenChicaUrl: String?,
    /** Alérgenos en español separados por "|". */
    val alergenos: String,
    val trazas: String,
    val nutriscore: String?,
    val ingredientes: String?
)

@Dao
interface ProductoDao {

    @Query("SELECT * FROM producto_info ORDER BY nombre COLLATE NOCASE ASC")
    suspend fun obtenerTodos(): List<ProductoEntidad>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(productos: List<ProductoEntidad>)

    @Query("DELETE FROM producto_info")
    suspend fun borrarTodos()

    @Transaction
    suspend fun reemplazarTodo(productos: List<ProductoEntidad>) {
        borrarTodos()
        guardar(productos)
    }
}
