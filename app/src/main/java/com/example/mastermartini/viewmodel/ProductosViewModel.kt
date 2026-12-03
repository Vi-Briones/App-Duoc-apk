package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.mastermartini.data.local.BaseDatosApp
import com.example.mastermartini.data.productos.OpenFoodFactsCliente
import com.example.mastermartini.data.productos.ProductoInfo
import com.example.mastermartini.data.productos.ProductosNoDisponiblesException
import com.example.mastermartini.data.productos.ProductosRepository
import com.example.mastermartini.data.productos.TraductorProductos
import com.example.mastermartini.model.EstadoContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Información de productos Master Martini (API externa Open Food Facts).
 * Es un apartado informativo: ingredientes, alérgenos y Nutri-Score.
 */
class ProductosViewModel(private val repository: ProductosRepository) : ViewModel() {

    private var todos: List<ProductoInfo> = emptyList()

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _estado = MutableStateFlow<EstadoContenido<List<ProductoInfo>>>(EstadoContenido.Cargando)
    val estado: StateFlow<EstadoContenido<List<ProductoInfo>>> = _estado.asStateFlow()

    /** true si se muestran los productos guardados porque la API no respondió. */
    private val _desdeCache = MutableStateFlow(false)
    val desdeCache: StateFlow<Boolean> = _desdeCache.asStateFlow()

    init {
        cargar()
    }

    fun cargar() {
        _estado.value = EstadoContenido.Cargando
        viewModelScope.launch {
            try {
                val resultado = repository.obtener()
                todos = resultado.productos
                _desdeCache.value = resultado.desdeCache
                aplicarFiltro()
            } catch (e: ProductosNoDisponiblesException) {
                todos = emptyList()
                _estado.value = EstadoContenido.Error(e.message.orEmpty())
            }
        }
    }

    fun actualizarBusqueda(texto: String) {
        _busqueda.value = texto
        if (todos.isNotEmpty()) aplicarFiltro()
    }

    fun obtenerPorCodigo(codigo: String): ProductoInfo? = todos.find { it.codigo == codigo }

    /** Busca por nombre, línea o alérgeno ("leche" muestra los que la contienen). */
    private fun aplicarFiltro() {
        val consulta = TraductorProductos.normalizar(_busqueda.value)
        val filtrados = if (consulta.isBlank()) todos else todos.filter { p ->
            TraductorProductos.normalizar(p.nombre).contains(consulta) ||
                TraductorProductos.normalizar(p.linea.orEmpty()).contains(consulta) ||
                p.alergenos.any { TraductorProductos.normalizar(it).contains(consulta) }
        }
        _estado.value = if (filtrados.isEmpty()) EstadoContenido.Vacio else EstadoContenido.Exito(filtrados)
    }

    companion object {
        /** Crea el ViewModel con la API real y el caché de Room. */
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                ProductosViewModel(
                    ProductosRepository(OpenFoodFactsCliente.servicio, BaseDatosApp.obtener(app).productoDao())
                )
            }
        }
    }
}
