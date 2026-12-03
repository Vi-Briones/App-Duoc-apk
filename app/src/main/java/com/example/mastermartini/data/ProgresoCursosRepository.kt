package com.example.mastermartini.data

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.edit
import com.example.mastermartini.model.Curso
import com.example.mastermartini.model.Logro

/**
 * Avance del cliente en los cursos: lecciones completadas y lecciones respondidas sin errores.
 * Se guarda en el teléfono separado por cuenta (igual que los videos guardados), así que al
 * cerrar y volver a abrir la app el avance y los logros siguen ahí.
 * Las claves de lección tienen la forma "cursoId_leccionId".
 */
object ProgresoCursosRepository {

    private const val ARCHIVO = "mm_progreso_cursos"
    private const val COMPLETADAS = "completadas_"
    private const val PERFECTAS = "perfectas_"
    private const val FECHAS = "fechas_"

    var completadas by mutableStateOf<Set<String>>(emptySet())
        private set
    var perfectas by mutableStateOf<Set<String>>(emptySet())
        private set
    /** Fecha (en milisegundos) en que se terminó cada curso, para el certificado. */
    var fechasTermino by mutableStateOf<Map<String, Long>>(emptyMap())
        private set

    private var prefs: SharedPreferences? = null
    private var cuenta: String? = null

    fun iniciar(context: Context) {
        prefs = context.applicationContext.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
    }

    /** Al iniciar sesión (o al restaurarla): carga el avance de esa cuenta. */
    fun cargarDe(correo: String) {
        val clave = correo.trim().lowercase()
        cuenta = clave
        completadas = prefs?.getStringSet(COMPLETADAS + clave, emptySet()).orEmpty().toSet()
        perfectas = prefs?.getStringSet(PERFECTAS + clave, emptySet()).orEmpty().toSet()
        // Se guarda como "cursoId|milisegundos"
        fechasTermino = prefs?.getStringSet(FECHAS + clave, emptySet()).orEmpty()
            .mapNotNull { dato ->
                val partes = dato.split("|")
                partes.getOrNull(1)?.toLongOrNull()?.let { partes[0] to it }
            }.toMap()
    }

    /** Al cerrar sesión: deja de mostrar el avance (queda guardado para esa cuenta). */
    fun limpiar() {
        cuenta = null
        completadas = emptySet()
        perfectas = emptySet()
        fechasTermino = emptyMap()
    }

    fun clave(cursoId: String, leccionId: String) = "${cursoId}_${leccionId}"

    /** Marca la lección como completada y devuelve los logros que se ganaron con ella. */
    fun completarLeccion(
        cursos: List<Curso>,
        cursoId: String,
        leccionId: String,
        sinErrores: Boolean
    ): List<Logro> {
        val antes = ReglasLogros.ganados(cursos, completadas, perfectas)
        val clave = clave(cursoId, leccionId)
        completadas = completadas + clave
        if (sinErrores) perfectas = perfectas + clave
        // La primera vez que se termina un curso queda registrada la fecha del certificado
        cursos.find { it.id == cursoId }
            ?.takeIf { ReglasLogros.cursoTerminado(it, completadas) && cursoId !in fechasTermino }
            ?.let { fechasTermino = fechasTermino + (cursoId to System.currentTimeMillis()) }
        persistir()
        return ReglasLogros.ganados(cursos, completadas, perfectas) - antes.toSet()
    }

    private fun persistir() {
        val clave = cuenta ?: return
        prefs?.edit {
            putStringSet(COMPLETADAS + clave, completadas)
            putStringSet(PERFECTAS + clave, perfectas)
            putStringSet(FECHAS + clave, fechasTermino.map { (curso, fecha) -> "$curso|$fecha" }.toSet())
        }
    }
}

/** Reglas de negocio de los logros: qué insignias existen y cuáles ya ganó el cliente. */
object ReglasLogros {

    val PRIMERA_LECCION = Logro(
        "primera_leccion", "Primer paso",
        "Completaste tu primera lección."
    )
    val SIN_ERRORES = Logro(
        "sin_errores", "Respuestas perfectas",
        "Respondiste todas las preguntas de una lección sin equivocarte."
    )
    val TODOS_LOS_CURSOS = Logro(
        "todos_los_cursos", "Maestro Master Martini",
        "Terminaste todos los cursos disponibles."
    )

    /** Nombre de la insignia de cada curso; si un curso nuevo no está aquí, usa su título. */
    private val nombrePorCurso = mapOf(
        "cur_1" to "Maestro del templado",
        "cur_2" to "Experto en vitrina"
    )

    fun logroDeCurso(curso: Curso) = Logro(
        "curso_${curso.id}",
        nombrePorCurso[curso.id] ?: "Curso terminado",
        "Terminaste el curso \"${curso.titulo}\"."
    )

    /** Todas las insignias posibles, en el orden en que se muestran en el perfil. */
    fun todos(cursos: List<Curso>): List<Logro> =
        listOf(PRIMERA_LECCION, SIN_ERRORES) + cursos.map { logroDeCurso(it) } + TODOS_LOS_CURSOS

    fun cursoTerminado(curso: Curso, completadas: Set<String>): Boolean =
        curso.lecciones.isNotEmpty() &&
            curso.lecciones.all { ProgresoCursosRepository.clave(curso.id, it.id) in completadas }

    /** Insignias ganadas según las lecciones completadas y las respondidas sin errores. */
    fun ganados(cursos: List<Curso>, completadas: Set<String>, perfectas: Set<String>): List<Logro> =
        todos(cursos).filter { logro ->
            when (logro) {
                PRIMERA_LECCION -> completadas.isNotEmpty()
                SIN_ERRORES -> perfectas.isNotEmpty()
                TODOS_LOS_CURSOS -> cursos.isNotEmpty() && cursos.all { cursoTerminado(it, completadas) }
                else -> cursos.any { logroDeCurso(it) == logro && cursoTerminado(it, completadas) }
            }
        }
}
