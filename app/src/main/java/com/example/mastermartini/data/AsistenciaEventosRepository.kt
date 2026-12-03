package com.example.mastermartini.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Eventos a los que el cliente confirmó asistencia. Se guarda en el teléfono separado por
 * cuenta (igual que los videos guardados): al cerrar y abrir la app la confirmación sigue ahí.
 */
object AsistenciaEventosRepository {

    private const val ARCHIVO = "mm_eventos"
    private const val PREFIJO = "confirmados_"

    private val _confirmados = MutableStateFlow<Set<String>>(emptySet())
    val confirmados: StateFlow<Set<String>> = _confirmados.asStateFlow()

    private var prefs: SharedPreferences? = null
    private var cuenta: String? = null

    fun iniciar(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    }

    /** Al iniciar sesión (o al restaurarla): carga las confirmaciones de esa cuenta. */
    fun cargarDe(correo: String) {
        val clave = correo.trim().lowercase()
        cuenta = clave
        _confirmados.value = prefs?.getStringSet(PREFIJO + clave, emptySet()).orEmpty().toSet()
    }

    /** Al cerrar sesión: deja de mostrarlas (quedan guardadas para esa cuenta). */
    fun limpiar() {
        cuenta = null
        _confirmados.value = emptySet()
    }

    /** Confirma la asistencia, o la cancela si ya estaba confirmada. */
    fun alternar(eventoId: String) {
        val actuales = _confirmados.value
        _confirmados.value = if (eventoId in actuales) actuales - eventoId else actuales + eventoId
        val clave = cuenta ?: return
        prefs?.edit { putStringSet(PREFIJO + clave, _confirmados.value) }
    }
}
