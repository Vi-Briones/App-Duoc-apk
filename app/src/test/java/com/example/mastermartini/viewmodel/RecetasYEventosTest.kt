package com.example.mastermartini.viewmodel

import com.example.mastermartini.model.EstadoContenido
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Recetas (búsqueda) y Eventos (confirmar asistencia). */
class RecetasYEventosTest {

    @Test
    fun elClienteBuscaRecetasPorNombreOCategoria() {
        val vm = RecetasViewModel()

        // Sin búsqueda se ven todas las recetas
        val todas = (vm.estado.value as EstadoContenido.Exito).datos
        assertEquals(4, todas.size)

        vm.actualizarBusqueda("milhojas") // por nombre
        assertEquals(listOf("rec_3"), (vm.estado.value as EstadoContenido.Exito).datos.map { it.id })

        vm.actualizarBusqueda("  CREMAS ") // por categoría, sin importar mayúsculas ni espacios
        assertEquals(listOf("rec_2"), (vm.estado.value as EstadoContenido.Exito).datos.map { it.id })

        vm.actualizarBusqueda("pizza")
        assertEquals(EstadoContenido.Vacio, vm.estado.value)

        vm.actualizarBusqueda("")
        assertEquals(4, (vm.estado.value as EstadoContenido.Exito).datos.size)
    }

    @Test
    fun elClienteConfirmaYCancelaSuAsistenciaAUnEvento() {
        val vm = EventosViewModel()
        val evento = vm.obtenerEventoPorId("ev_1")!!
        assertEquals("Taller Presencial: Tortas de Vitrina", evento.titulo)
        val antes = evento.id in vm.eventosConfirmados.value

        vm.alternarAsistencia(evento.id)
        assertEquals(!antes, evento.id in vm.eventosConfirmados.value)

        // Se mantiene al volver a entrar a la pantalla (otro ViewModel)
        assertEquals(!antes, evento.id in EventosViewModel().eventosConfirmados.value)

        vm.alternarAsistencia(evento.id)
        assertEquals(antes, evento.id in vm.eventosConfirmados.value)
        assertTrue(vm.estado.value is EstadoContenido.Exito)
    }
}
