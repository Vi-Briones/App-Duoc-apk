package com.example.mastermartini.viewmodel

import com.example.mastermartini.data.productos.ProductoInfo
import com.example.mastermartini.data.productos.ProductosRepository
import com.example.mastermartini.data.productos.ResultadoProductos
import com.example.mastermartini.model.EstadoContenido
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProductosViewModelTest {

    private val repository = mockk<ProductosRepository>()

    private fun producto(codigo: String, nombre: String, linea: String? = null, alergenos: List<String> = emptyList()) =
        ProductoInfo(codigo, nombre, linea, null, null, null, alergenos, emptyList(), null, null)

    @Before
    fun preparar() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun limpiar() = Dispatchers.resetMain()

    @Test
    fun elClienteBuscaPorNombreLineaOAlergeno() {
        val crema = producto("1", "Crema Vegetal", alergenos = listOf("Leche"))
        val pistacho = producto("2", "Gran Pistacchio", linea = "Caravella", alergenos = listOf("Frutos secos"))
        val azucar = producto("3", "Azúcar Delice")
        coEvery { repository.obtener() } returns ResultadoProductos(listOf(crema, pistacho, azucar), desdeCache = false)
        val vm = ProductosViewModel(repository)

        vm.actualizarBusqueda("caravella")
        assertEquals(EstadoContenido.Exito(listOf(pistacho)), vm.estado.value)
        vm.actualizarBusqueda("leche")
        assertEquals(EstadoContenido.Exito(listOf(crema)), vm.estado.value)
        vm.actualizarBusqueda("azucar") // sin tilde
        assertEquals(EstadoContenido.Exito(listOf(azucar)), vm.estado.value)
        vm.actualizarBusqueda("chocolate blanco")
        assertEquals(EstadoContenido.Vacio, vm.estado.value)
        assertEquals(pistacho, vm.obtenerPorCodigo("2"))
    }
}
