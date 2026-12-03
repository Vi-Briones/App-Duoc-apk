package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.CursoRepository
import com.example.mastermartini.data.RecetaRepository
import com.example.mastermartini.data.ProgresoCursosRepository
import com.example.mastermartini.data.ReglasLogros
import com.example.mastermartini.model.Curso
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.model.Leccion
import com.example.mastermartini.model.Logro
import com.example.mastermartini.model.Receta
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CursosViewModel(
    private val repository: CursoRepository = CursoRepository(),
    private val recetas: RecetaRepository = RecetaRepository()
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoContenido<List<Curso>>>(EstadoContenido.Cargando)
    val estado: StateFlow<EstadoContenido<List<Curso>>> = _estado.asStateFlow()

    /** Lecciones completadas ("cursoId_leccionId"), guardadas en el teléfono por cuenta. */
    val leccionesCompletadas: Set<String>
        get() = ProgresoCursosRepository.completadas

    init {
        cargarCursos()
    }

    fun cargarCursos() {
        _estado.value = EstadoContenido.Cargando
        try {
            val cursos = repository.obtenerCursos()
            _estado.value = if (cursos.isEmpty()) {
                EstadoContenido.Vacio
            } else {
                EstadoContenido.Exito(cursos)
            }
        } catch (e: Exception) {
            _estado.value = EstadoContenido.Error("No pudimos cargar los cursos. Intenta nuevamente.")
        }
    }

    fun obtenerCursoPorId(id: String): Curso? = repository.obtenerPorId(id)

    fun claveLeccion(cursoId: String, leccionId: String): String =
        ProgresoCursosRepository.clave(cursoId, leccionId)

    fun estaCompletada(cursoId: String, leccionId: String): Boolean =
        claveLeccion(cursoId, leccionId) in leccionesCompletadas

    /** Las lecciones se abren en orden: la primera siempre, las demás al terminar la anterior. */
    fun estaDisponible(curso: Curso, leccion: Leccion): Boolean {
        val anterior = curso.lecciones.sortedBy { it.orden }.lastOrNull { it.orden < leccion.orden }
        return anterior == null || estaCompletada(curso.id, anterior.id) || estaCompletada(curso.id, leccion.id)
    }

    /** Completa la lección y devuelve los logros nuevos (para felicitar al cliente). */
    fun completarLeccion(cursoId: String, leccionId: String, sinErrores: Boolean): List<Logro> =
        ProgresoCursosRepository.completarLeccion(repository.obtenerCursos(), cursoId, leccionId, sinErrores)

    /** Lecciones completadas de un curso, para la barra de avance de la lista. */
    fun completadasDe(curso: Curso): Int =
        curso.lecciones.count { estaCompletada(curso.id, it.id) }

    /** Receta para "Ponlo en práctica" de una lección, o null. */
    fun recetaDe(leccion: Leccion): Receta? = leccion.recetaId?.let { recetas.obtenerPorId(it) }

    /** Datos del certificado: nombre del cliente y fecha en que terminó el curso. */
    fun nombreParaCertificado(): String =
        AuthRepository.usuarioActual?.nombre?.takeIf { it.isNotBlank() } ?: "Cliente Master Martini"

    fun fechaTermino(curso: Curso): String {
        val fecha = ProgresoCursosRepository.fechasTermino[curso.id] ?: System.currentTimeMillis()
        return SimpleDateFormat("d 'de' MMMM 'de' yyyy", Locale.forLanguageTag("es-CL")).format(Date(fecha))
    }

    fun cursoTerminado(curso: Curso): Boolean =
        ReglasLogros.cursoTerminado(curso, leccionesCompletadas)
}
