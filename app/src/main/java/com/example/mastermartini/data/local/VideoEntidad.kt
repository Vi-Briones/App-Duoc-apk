package com.example.mastermartini.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Copia local (Room) de un video del catálogo, para mostrar la lista al instante
 * y aunque no haya internet. Las URLs prefirmadas vencen: [urlExpiraEnMs] indica
 * hasta cuándo sirven; después el reproductor pide una nueva al servidor.
 */
@Entity(tableName = "video_catalogo")
data class VideoEntidad(
    @PrimaryKey val id: Long,
    val titulo: String,
    val descripcion: String,
    val categoria: String,
    val urlVideo: String,
    val urlMiniatura: String?,
    val miniaturaPredeterminada: String?,
    val vistas: Long,
    val urlExpiraEnMs: Long,
    /** Posición en la lista que entregó el servidor (más nuevo primero). */
    val orden: Int
)
