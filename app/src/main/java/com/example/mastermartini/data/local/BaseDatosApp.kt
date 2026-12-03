package com.example.mastermartini.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Base de datos local de la app (Room): caché del catálogo de videos y de los productos (API externa). */
@Database(entities = [VideoEntidad::class, ProductoEntidad::class], version = 2, exportSchema = false)
abstract class BaseDatosApp : RoomDatabase() {

    abstract fun videoDao(): VideoDao

    abstract fun productoDao(): ProductoDao

    companion object {
        @Volatile
        private var instancia: BaseDatosApp? = null

        fun obtener(context: Context): BaseDatosApp =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    BaseDatosApp::class.java,
                    "master_martini.db"
                )
                    // Es solo un caché: si cambia la estructura se borra y se vuelve a llenar.
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instancia = it }
            }
    }
}
