package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.RecetaRepository
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.model.Receta
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class RecetasViewModel(
    private val repository: RecetaRepository = RecetaRepository()
) : ViewModel() {

    private var todasLasRecetas: List<Receta> = emptyList()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _estado = MutableStateFlow<EstadoContenido<List<Receta>>>(EstadoContenido.Cargando)
    val estado: StateFlow<EstadoContenido<List<Receta>>> = _estado.asStateFlow()

    init {
        cargarRecetas()
    }

    fun cargarRecetas() {
        _estado.value = EstadoContenido.Cargando
        try {
            todasLasRecetas = repository.obtenerRecetas()
            aplicarFiltro(_busqueda.value)
        } catch (e: Exception) {
            _estado.value = EstadoContenido.Error("No pudimos cargar las recetas. Intenta nuevamente.")
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
        aplicarFiltro(texto)
    }

    private fun aplicarFiltro(texto: String) {
        val consulta = texto.trim()
        val filtradas = if (consulta.isBlank()) {
            todasLasRecetas
        } else {
            todasLasRecetas.filter { receta ->
                receta.titulo.contains(consulta, ignoreCase = true) ||
                        receta.categoria.contains(consulta, ignoreCase = true)
            }
        }

        _estado.value = if (filtradas.isEmpty()) {
            EstadoContenido.Vacio
        } else {
            EstadoContenido.Exito(filtradas)
        }
    }

    fun obtenerRecetaPorId(id: String): Receta? = repository.obtenerPorId(id)
}