package com.example.mastermartini.model

sealed interface EstadoContenido<out T> {
    data object Cargando : EstadoContenido<Nothing>
    data object Vacio : EstadoContenido<Nothing>
    data class Error(val mensaje: String) : EstadoContenido<Nothing>
    data class Exito<T>(val datos: T) : EstadoContenido<T>
}