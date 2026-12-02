package com.example.mastermartini.viewmodel

import androidx.lifecycle.ViewModel
import com.example.mastermartini.data.EventoRepository
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.model.Evento
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class EventosViewModel(
    private val repository: EventoRepository = EventoRepository()
) : ViewModel() {

    companion object {
        // Se mantiene en memoria aunque salgas y vuelvas a entrar a la pantalla
        private val _eventosConfirmados = MutableStateFlow<Set<String>>(emptySet())
    }

    val eventosConfirmados: StateFlow<Set<String>> = _eventosConfirmados.asStateFlow()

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
        _eventosConfirmados.update { actuales ->
            if (eventoId in actuales) actuales - eventoId else actuales + eventoId
        }
    }
}