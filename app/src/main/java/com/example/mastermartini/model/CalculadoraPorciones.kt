package com.example.mastermartini.model

import kotlin.math.ceil
import kotlin.math.round

/**
 * Ajusta las cantidades de una receta a las porciones que quiere el cliente.
 * Ejemplo: un queque para 4 porciones lleva 120 g de harina; para 8 porciones, 240 g.
 * Las cantidades se redondean para que sean fáciles de medir en la cocina.
 */
object CalculadoraPorciones {

    const val PORCIONES_MIN = 1
    const val PORCIONES_MAX = 60

    /** Limita lo que elige el cliente a un rango razonable. */
    fun limitar(porciones: Int): Int = porciones.coerceIn(PORCIONES_MIN, PORCIONES_MAX)

    /** Factor por el que se multiplica cada cantidad. */
    fun factor(porcionesBase: Int, porcionesDeseadas: Int): Double {
        require(porcionesBase > 0) { "La receta debe rendir al menos 1 porción" }
        return limitar(porcionesDeseadas).toDouble() / porcionesBase
    }

    /** Texto listo para mostrar: "240 g de harina", "1,5 litros de crema", "3 huevos". */
    fun texto(ingrediente: Ingrediente, porcionesBase: Int, porcionesDeseadas: Int): String {
        val cantidad = ingrediente.cantidad
        val unidad = ingrediente.unidad
        if (cantidad == null || unidad == null) return ingrediente.nombre
        val escalada = cantidad * factor(porcionesBase, porcionesDeseadas)
        return when (unidad) {
            Unidad.GRAMOS, Unidad.KILOS -> peso(if (unidad == Unidad.KILOS) escalada * 1000 else escalada, ingrediente.nombre)
            Unidad.MILILITROS, Unidad.LITROS -> volumen(if (unidad == Unidad.LITROS) escalada * 1000 else escalada, ingrediente.nombre)
            Unidad.CUCHARADITAS, Unidad.CUCHARADAS -> cucharas(escalada, unidad, ingrediente.nombre)
            Unidad.UNIDADES -> unidades(escalada, ingrediente)
        }
    }

    // ---------- Formato por tipo de medida ----------

    /** Bajo 1 kg en gramos (redondeado a 5 g); desde 1 kg en kilos con hasta 2 decimales. */
    private fun peso(gramos: Double, nombre: String): String =
        if (gramos >= 1000) "${numero(gramos / 1000, 2)} kg de $nombre"
        else "${gramosRedondeados(gramos)} g de $nombre"

    /** Bajo 1 litro en ml (redondeado a 5 ml); desde 1 litro en litros. */
    private fun volumen(ml: Double, nombre: String): String {
        if (ml < 1000) return "${gramosRedondeados(ml)} ml de $nombre"
        val litros = ml / 1000
        val texto = numero(litros, 2)
        return "$texto ${if (texto == "1") "litro" else "litros"} de $nombre"
    }

    /** Cucharas a la media más cercana (mínimo media): "½ cucharadita", "1 ½ cucharaditas". */
    private fun cucharas(cantidad: Double, unidad: Unidad, nombre: String): String {
        val medias = (round(cantidad * 2) / 2).coerceAtLeast(0.5)
        val enteras = medias.toInt()
        val texto = when {
            enteras == 0 -> "½"
            medias > enteras -> "$enteras ½"
            else -> "$enteras"
        }
        return "$texto ${if (medias <= 1.0) unidad.singular else unidad.plural} de $nombre"
    }

    /** Huevos y similares: siempre enteros, redondeando hacia arriba (mínimo 1). */
    private fun unidades(cantidad: Double, ingrediente: Ingrediente): String {
        val enteras = ceil(cantidad - 0.25).toInt().coerceAtLeast(1)
        return "$enteras ${if (enteras == 1) ingrediente.nombreSingular else ingrediente.nombre}"
    }

    /** Redondea a múltiplos de 5 (mínimo 5) para medir con balanza o jarro. */
    private fun gramosRedondeados(valor: Double): Int =
        if (valor < 5) maxOf(1, round(valor).toInt()) else (round(valor / 5) * 5).toInt()

    /** Número con coma decimal chilena y sin ceros sobrantes: 1.5 -> "1,5", 2.0 -> "2". */
    fun numero(valor: Double, decimales: Int): String {
        var potencia = 1.0
        repeat(decimales) { potencia *= 10 }
        val redondeado = round(valor * potencia) / potencia
        val entero = redondeado.toLong()
        if (redondeado == entero.toDouble()) return entero.toString()
        return redondeado.toString().trimEnd('0').replace('.', ',')
    }
}
