package com.example.mastermartini.data.productos

import com.example.mastermartini.data.local.ProductoDao
import com.example.mastermartini.data.local.ProductoEntidad
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

/** Open Food Facts (Retrofit) + caché en Room. */
class ProductosRepositoryTest {

    private val servicio = mockk<OpenFoodFactsServicio>()
    private val dao = mockk<ProductoDao>(relaxed = true)

    private fun off(code: String, nombre: String, brands: String = "Master Martini") =
        ProductoOff(code, nombre, null, null, brands, null, null, null, listOf("en:milk"), null, "c", null, null)

    private fun entidad(code: String, nombre: String) =
        ProductoEntidad(code, nombre, null, null, null, null, "Leche", "", "C", null)

    @Test
    fun muestraSoloProductosMasterMartiniConInformacionYLosGuardaEnRoom() = runTest {
        val codigos = ProductosRepository.CODIGOS_CONOCIDOS
        coEvery { dao.obtenerTodos() } returns emptyList()
        // El primero viene solo con nombre y foto (sin ingredientes ni alérgenos)
        val sinDatos = off(codigos[0], "Ariba").copy(allergensTags = null)
        coEvery { servicio.buscar(any(), any(), any(), any(), any()) } returns RespuestaBusqueda(
            codigos.size + 1,
            listOf(sinDatos) + codigos.drop(1).mapIndexed { i, c -> off(c, "Producto $i") } + off("999", "Ajeno", brands = "Otra")
        )
        val guardados = slot<List<ProductoEntidad>>()
        coEvery { dao.guardar(capture(guardados)) } returns Unit

        val r = ProductosRepository(servicio, dao).obtener()

        assertFalse(r.desdeCache)
        // Otras marcas y fichas vacías no se muestran...
        assertEquals(codigos.size - 1, r.productos.size)
        assertTrue(r.productos.none { it.codigo == "999" || it.nombre == "Ariba" })
        // ...pero la vacía se guarda: si Open Food Facts la completa, aparecerá sola
        assertEquals(codigos.size, guardados.captured.size)
        coVerify(exactly = 0) { servicio.producto(any(), any()) }
    }

    @Test
    fun sinInternetMuestraLosProductosGuardadosEnElTelefono() = runTest {
        coEvery { dao.obtenerTodos() } returns listOf(entidad("1", "Burro"), entidad("2", "Azúcar"))
        coEvery { servicio.buscar(any(), any(), any(), any(), any()) } throws IOException("sin red")
        coEvery { servicio.producto(any(), any()) } throws IOException("sin red")

        val r = ProductosRepository(servicio, dao).obtener()

        assertTrue(r.desdeCache)
        assertEquals(listOf("Azúcar", "Burro"), r.productos.map { it.nombre })
        assertEquals(listOf("Leche"), r.productos[0].alergenos)
        // Se detiene al primer rechazo en vez de insistir con los 25 códigos
        coVerify(exactly = 1) { servicio.producto(any(), any()) }
    }
}
