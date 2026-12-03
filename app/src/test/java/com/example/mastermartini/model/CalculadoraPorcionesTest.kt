package com.example.mastermartini.model

import com.example.mastermartini.viewmodel.RecetasViewModel
import org.junit.Assert.assertEquals
import org.junit.Test

/** Calculadora de porciones: el cliente elige cuántas porciones quiere y la receta se ajusta. */
class CalculadoraPorcionesTest {

    private fun texto(cantidad: Double?, unidad: Unidad?, nombre: String, base: Int, deseadas: Int) =
        CalculadoraPorciones.texto(Ingrediente(cantidad, unidad, nombre), base, deseadas)

    @Test
    fun quequeDe4PorcionesAjustadoA8() {
        val queque = RecetasViewModel().obtenerRecetaPorId("rec_4")!!
        assertEquals(4, queque.porcionesBase)

        val para8 = queque.ingredientes.map { CalculadoraPorciones.texto(it, queque.porcionesBase, 8) }

        assertEquals(
            listOf(
                "240 g de harina sin polvos de hornear",
                "200 g de azúcar",
                "4 huevos",
                "120 ml de crema vegetal Master Martini",
                "80 ml de aceite vegetal",
                "2 cucharaditas de polvos de hornear",
                "1 cucharadita de esencia de vainilla"
            ),
            para8
        )
    }

    @Test
    fun cantidadesGrandesYChicasSeMuestranEnMedidasDeCocina() {
        // Pasa a kilos y litros desde 1000 g / 1000 ml
        assertEquals("1,5 kg de cobertura", texto(500.0, Unidad.GRAMOS, "cobertura", 12, 36))
        assertEquals("1 litro de leche", texto(500.0, Unidad.MILILITROS, "leche", 2, 4))
        // Gramos redondeados a 5 y nunca en cero
        assertEquals("15 g de mantequilla", texto(40.0, Unidad.GRAMOS, "mantequilla", 12, 5))
        assertEquals("1 g de sal", texto(1.0, Unidad.GRAMOS, "sal", 4, 1))
        // Cucharaditas en medias, nunca menos de ½
        assertEquals("½ cucharadita de sal", texto(0.5, Unidad.CUCHARADITAS, "sal", 12, 1))
        // Ingredientes "a gusto" no cambian
        assertEquals("Azúcar flor para espolvorear", texto(null, null, "Azúcar flor para espolvorear", 8, 16))
        // El cliente no puede pedir 0 ni más de 60 porciones
        assertEquals(1, CalculadoraPorciones.limitar(0))
        assertEquals(60, CalculadoraPorciones.limitar(500))
    }
}
