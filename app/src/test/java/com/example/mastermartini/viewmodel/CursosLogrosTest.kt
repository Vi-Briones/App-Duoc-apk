package com.example.mastermartini.viewmodel

import com.example.mastermartini.data.ProgresoCursosRepository
import com.example.mastermartini.data.ReglasLogros
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Cursos: lecciones en orden, preguntas al final de cada lección e insignias (logros).
 * Es lo que diferencia un curso de una receta.
 */
class CursosLogrosTest {

    private lateinit var vm: CursosViewModel

    @Before
    fun preparar() {
        ProgresoCursosRepository.limpiar() // cada prueba parte sin avance
        vm = CursosViewModel()
    }

    @Test
    fun lasLeccionesSeAbrenEnOrdenYCadaUnaTienePreguntas() {
        val curso = vm.obtenerCursoPorId("cur_1")!!
        val (leccion1, leccion2, leccion3) = curso.lecciones

        // Al empezar solo está abierta la primera lección
        assertTrue(vm.estaDisponible(curso, leccion1))
        assertFalse(vm.estaDisponible(curso, leccion2))
        assertFalse(vm.estaDisponible(curso, leccion3))

        // Al completar la 1 se abre la 2, pero la 3 sigue bloqueada
        vm.completarLeccion("cur_1", leccion1.id, sinErrores = false)
        assertTrue(vm.estaDisponible(curso, leccion2))
        assertFalse(vm.estaDisponible(curso, leccion3))
        assertEquals(1, vm.completadasDe(curso))

        // Todas las lecciones traen preguntas con una respuesta correcta válida
        val cursos = listOf(curso, vm.obtenerCursoPorId("cur_2")!!)
        cursos.flatMap { it.lecciones }.forEach { leccion ->
            assertTrue(leccion.preguntas.isNotEmpty())
            leccion.preguntas.forEach { assertTrue(it.correcta in it.opciones.indices) }
        }
    }

    @Test
    fun laPrimeraLeccionDaPrimerPasoYResponderSinErroresDaRespuestasPerfectas() {
        // Con errores: solo gana "Primer paso" (no se castiga, pero no hay insignia de perfectas)
        val conErrores = vm.completarLeccion("cur_1", "lec_1_1", sinErrores = false)
        assertEquals(listOf(ReglasLogros.PRIMERA_LECCION), conErrores)

        // Sin errores en la siguiente: gana "Respuestas perfectas"
        val sinErrores = vm.completarLeccion("cur_1", "lec_1_2", sinErrores = true)
        assertEquals(listOf(ReglasLogros.SIN_ERRORES), sinErrores)
    }

    @Test
    fun terminarUnCursoDaSuInsigniaUnaSolaVez() {
        val curso = vm.obtenerCursoPorId("cur_2")!!
        vm.completarLeccion("cur_2", "lec_2_1", sinErrores = false)
        assertFalse(vm.cursoTerminado(curso))

        val ganados = vm.completarLeccion("cur_2", "lec_2_2", sinErrores = false)
        assertTrue(vm.cursoTerminado(curso))
        assertEquals("Experto en vitrina", ganados.single().titulo)

        // Certificado: sin sesión usa un nombre genérico y muestra la fecha en que lo terminó
        assertEquals("Cliente Master Martini", vm.nombreParaCertificado())
        assertTrue(curso.id in ProgresoCursosRepository.fechasTermino)
        assertTrue(vm.fechaTermino(curso).contains(" de "))

        // "Ponlo en práctica": cada lección lleva a una receta relacionada
        assertEquals("Crema Chantilly Firme para Vitrina", vm.recetaDe(curso.lecciones[0])!!.titulo)

        // Repasar el curso no vuelve a entregar la insignia
        assertTrue(vm.completarLeccion("cur_2", "lec_2_2", sinErrores = false).isEmpty())
    }

    @Test
    fun terminarTodosLosCursosDaMaestroMasterMartini() {
        listOf("lec_2_1", "lec_2_2").forEach { vm.completarLeccion("cur_2", it, sinErrores = false) }
        listOf("lec_1_1", "lec_1_2").forEach { vm.completarLeccion("cur_1", it, sinErrores = false) }

        val ultimos = vm.completarLeccion("cur_1", "lec_1_3", sinErrores = false).map { it.titulo }
        assertEquals(listOf("Maestro del templado", "Maestro Master Martini"), ultimos)

        // Al cerrar sesión deja de mostrarse el avance
        ProgresoCursosRepository.limpiar()
        assertTrue(vm.leccionesCompletadas.isEmpty())
    }
}
