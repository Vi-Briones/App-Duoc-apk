package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.AsistenciaEventosRepository
import com.example.mastermartini.data.EventoRepository
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.model.Evento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EventosViewModel(
    private val repository: EventoRepository = EventoRepository()
) : ViewModel() {

    /** Eventos con asistencia confirmada (guardados en el teléfono para la cuenta). */
    val eventosConfirmados: StateFlow<Set<String>> = AsistenciaEventosRepository.confirmados

    private val _estado = MutableStateFlow<EstadoContenido<List<Evento>>>(EstadoContenido.Cargando)
    val estado: StateFlow<EstadoContenido<List<Evento>>> = _estado.asStateFlow()

    init {
        cargarEventos()
    }

    fun cargarEventos() {
        _estado.value = EstadoContenido.Cargando
        try {
            val eventos = repository.obtenerEventos()
            _estado.value = if (eventos.isEmpty()) {
                EstadoContenido.Vacio
            } else {
                EstadoContenido.Exito(eventos)
            }
        } catch (e: Exception) {
            _estado.value = EstadoContenido.Error("No pudimos cargar la agenda de eventos. Intenta nuevamente.")
        }
    }

    fun obtenerEventoPorId(id: String): Evento? = repository.obtenerPorId(id)

    fun alternarAsistencia(eventoId: String) {
        AsistenciaEventosRepository.alternar(eventoId)
    }
}