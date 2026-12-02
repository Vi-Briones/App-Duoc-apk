package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.CursoRepository
import com.example.mastermartini.model.Curso
import com.example.mastermartini.model.EstadoContenido
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CursosViewModel(
    private val repository: CursoRepository = CursoRepository()
) : ViewModel() {

    companion object {
        // Guarda las lecciones completadas ("cursoId_leccionId") aunque salgas de la pantalla
        private val _leccionesCompletadas = MutableStateFlow<Set<String>>(emptySet())
    }

    val leccionesCompletadas: StateFlow<Set<String>> = _leccionesCompletadas.asStateFlow()

    private val _estado = MutableStateFlow<EstadoContenido<List<Curso>>>(EstadoContenido.Cargando)
    val estado: StateFlow<EstadoContenido<List<Curso>>> = _estado.asStateFlow()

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

    fun marcarLeccionCompletada(cursoId: String, leccionId: String) {
        val clave = "${cursoId}_${leccionId}"
        _leccionesCompletadas.update { it + clave }
    }

    fun claveLeccion(cursoId: String, leccionId: String): String = "${cursoId}_${leccionId}"
}