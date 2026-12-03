package com.example.mastermartini.data.productos

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Información de productos: solo marca Master Martini y en español para el cliente. */
class TraductorProductosTest {

    private fun producto(brands: String?, nombreEs: String? = null) = ProductoOff(
        "8003180003443", "Crema al Cioccolato", nombreEs, null, brands, "1 kg",
        "https://images.openfoodfacts.org/a.jpg", null,
        listOf("en:milk", "en:nuts", "fr:milk", "en:eggs"), null, "d", null, "Leche, azúcar"
    )

    @Test
    fun soloMuestraProductosMasterMartiniTraducidosAlEspanol() {
        // Otras marcas de Open Food Facts no se muestran
        assertNull(TraductorProductos.desdeApi(producto(brands = "Otra marca")))
        assertNull(TraductorProductos.desdeApi(producto(brands = "Martini")))

        val p = TraductorProductos.desdeApi(producto(brands = "Golden Cioc, MASTER  MARTINI", nombreEs = "Crema de chocolate"))!!
        assertEquals("Crema de chocolate", p.nombre)
        assertEquals("Golden Cioc", p.linea)
        // Alérgenos en español y sin repetir
        assertEquals(listOf("Leche", "Frutos secos", "Huevo"), p.alergenos)
        assertEquals("D", p.nutriscore)
        assertEquals("Leche, azúcar", p.ingredientes)
    }
}
