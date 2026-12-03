package com.example.mastermartini.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.model.Logro
import com.example.mastermartini.model.Pregunta
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.ControlTamanoTexto
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.ui.components.vibrarCorto
import com.example.mastermartini.viewmodel.CursosViewModel

private val RojoError = Color(0xFFB3261E)

@Composable
fun DetalleCursoScreen(
    cursoId: String,
    onVolver: () -> Unit,
    onAbrirReceta: (String) -> Unit = {},
    viewModel: CursosViewModel = viewModel()
) {
    val context = LocalContext.current
    val curso = viewModel.obtenerCursoPorId(cursoId)
    val leccionesOrdenadas = remember(curso) {
        curso?.lecciones?.sortedBy { it.orden }.orEmpty()
    }
    val completadas = viewModel.leccionesCompletadas

    // Se guarda el id (rememberSaveable) para volver a la misma lección después de ver la receta
    var leccionAbiertaId by rememberSaveable { mutableStateOf<String?>(null) }
    val leccionAbierta = leccionesOrdenadas.find { it.id == leccionAbiertaId }
    var verCertificado by rememberSaveable { mutableStateOf(false) }
    var escalaTexto by remember { mutableFloatStateOf(1.0f) }
    // Respuesta elegida en cada pregunta de la lección abierta (índice de pregunta -> opción)
    val respuestas = remember { mutableStateMapOf<Int, Int>() }
    var logrosNuevos by remember { mutableStateOf<List<Logro>>(emptyList()) }

    val totalLecciones = leccionesOrdenadas.size

    // Felicitación cuando se gana una o más insignias
    if (logrosNuevos.isNotEmpty()) {
        DialogoLogros(logros = logrosNuevos, onCerrar = { logrosNuevos = emptyList() })
    }

    // Si hay una lección abierta, el botón "Atrás" del teléfono vuelve al detalle del curso
    BackHandler(enabled = leccionAbierta != null || verCertificado) {
        leccionAbiertaId = null
        verCertificado = false
    }

    // Qué se muestra: el detalle, una lección o el certificado. El cambio entre ellas se anima.
    val vista = when {
        verCertificado && curso != null && viewModel.cursoTerminado(curso) -> "certificado"
        leccionAbierta != null && curso != null -> "leccion:${leccionAbierta.id}"
        else -> "detalle"
    }

    AnimatedContent(
        targetState = vista,
        transitionSpec = {
            (fadeIn(tween(300)) + slideInVertically(tween(300)) { it / 12 }) togetherWith fadeOut(tween(200))
        },
        label = "vistaCurso"
    ) { vistaActual ->

    // Certificado del curso terminado
    if (vistaActual == "certificado" && curso != null) {
        PantallaCertificado(
            nombre = viewModel.nombreParaCertificado(),
            curso = curso.titulo,
            instructor = curso.instructor,
            fecha = viewModel.fechaTermino(curso),
            onVolver = { verCertificado = false }
        )
        return@AnimatedContent
    }

    // Vista a pantalla completa cuando el usuario abre una lección
    val actual = leccionesOrdenadas.find { "leccion:${it.id}" == vistaActual }
    if (actual != null && curso != null) {
        val indiceActual = leccionesOrdenadas.indexOfFirst { it.id == actual.id }
        val siguiente = leccionesOrdenadas.getOrNull(indiceActual + 1)
        val scrollLectura = rememberScrollState()
        val todasRespondidas = actual.preguntas.indices.all { it in respuestas }

        // Al cambiar de lección: vuelve arriba y borra las respuestas anteriores
        LaunchedEffect(actual.id) {
            respuestas.clear()
            scrollLectura.scrollTo(0)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ColoresMarca.Fondo)
                .verticalScroll(scrollLectura)
        ) {
            EncabezadoVerde(titulo = "LECCIÓN ${actual.orden} DE $totalLecciones") {}

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ControlTamanoTexto(
                    escala = escalaTexto,
                    onDisminuir = { escalaTexto = (escalaTexto - 0.2f).coerceAtLeast(1.0f) },
                    onAumentar = { escalaTexto = (escalaTexto + 0.2f).coerceAtMost(1.4f) }
                )

                Text(
                    text = actual.titulo,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (24 * escalaTexto).sp,
                    lineHeight = (30 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                Text(
                    text = "Lectura estimada: ${actual.duracion}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (15 * escalaTexto).sp,
                    color = ColoresMarca.Verde
                )

                // Tarjeta con el texto completo de la lección
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = actual.resumen,
                        fontSize = (17 * escalaTexto).sp,
                        lineHeight = (26 * escalaTexto).sp,
                        color = ColoresMarca.TextoPrincipal,
                        modifier = Modifier.padding(18.dp)
                    )
                }

                // "Ponlo en práctica": receta relacionada con la lección
                viewModel.recetaDe(actual)?.let { receta ->
                    OutlinedButton(
                        onClick = { onAbrirReceta(receta.id) },
                        border = BorderStroke(2.dp, ColoresMarca.Dorado),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.TextoPrincipal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 64.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Restaurant,
                            contentDescription = null,
                            tint = ColoresMarca.Dorado,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ponlo en práctica",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = (16 * escalaTexto).sp
                            )
                            Text(
                                text = "Receta: ${receta.titulo}",
                                fontSize = (15 * escalaTexto).sp,
                                color = ColoresMarca.TextoSecundario
                            )
                        }
                    }
                }

                // Preguntas para comprobar lo aprendido
                if (actual.preguntas.isNotEmpty()) {
                    Text(
                        text = "Comprueba lo que aprendiste",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = (20 * escalaTexto).sp,
                        color = ColoresMarca.TextoPrincipal
                    )
                    actual.preguntas.forEachIndexed { indice, pregunta ->
                        TarjetaPregunta(
                            numero = indice + 1,
                            pregunta = pregunta,
                            elegida = respuestas[indice],
                            escala = escalaTexto,
                            onElegir = { opcion -> respuestas[indice] = opcion }
                        )
                    }
                }

                // Acción principal: completar (después de responder) y pasar a la siguiente
                Button(
                    onClick = {
                        val sinErrores = actual.preguntas.isNotEmpty() &&
                            actual.preguntas.withIndex().all { (i, p) -> respuestas[i] == p.correcta }
                        val ganados = viewModel.completarLeccion(cursoId, actual.id, sinErrores)
                        if (ganados.isNotEmpty()) {
                            vibrarCorto(context)
                            logrosNuevos = ganados
                        }
                        leccionAbiertaId = siguiente?.id
                        // Al terminar la última lección se muestra el certificado
                        if (siguiente == null && viewModel.cursoTerminado(curso)) verCertificado = true
                    },
                    enabled = todasRespondidas,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColoresMarca.Verde,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Text(
                        text = when {
                            !todasRespondidas -> "Responde las preguntas para seguir"
                            siguiente != null -> "Completar y seguir"
                            else -> "Finalizar curso"
                        },
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textAlign = TextAlign.Center
                    )
                }

                OutlinedButton(
                    onClick = { leccionAbiertaId = null },
                    border = BorderStroke(2.dp, ColoresMarca.Verde),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    Text(
                        text = "Volver al curso",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp
                    )
                }
            }
        }
        return@AnimatedContent
    }

    // Vista principal del detalle del curso
    val cantidadCompletadas = leccionesOrdenadas.count { leccion ->
        viewModel.claveLeccion(cursoId, leccion.id) in completadas
    }
    val progreso = if (totalLecciones > 0) cantidadCompletadas.toFloat() / totalLecciones else 0f
    val cursoTerminado = totalLecciones > 0 && cantidadCompletadas == totalLecciones

    val siguientePendiente = leccionesOrdenadas.firstOrNull { leccion ->
        viewModel.claveLeccion(cursoId, leccion.id) !in completadas
    } ?: leccionesOrdenadas.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoVerde(titulo = "DETALLE DEL CURSO") {}

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ControlTamanoTexto(
                escala = escalaTexto,
                onDisminuir = { escalaTexto = (escalaTexto - 0.2f).coerceAtLeast(1.0f) },
                onAumentar = { escalaTexto = (escalaTexto + 0.2f).coerceAtMost(1.4f) }
            )

            if (curso == null) {
                Text(
                    text = "No se encontró el curso seleccionado.",
                    fontSize = (18 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )
            } else {
                Image(
                    painter = painterResource(id = curso.imagenRes),
                    contentDescription = curso.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Text(
                    text = "CURSO PASO A PASO · NIVEL ${curso.nivel.uppercase()}",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (13 * escalaTexto).sp,
                    color = ColoresMarca.Verde
                )

                Text(
                    text = curso.titulo,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (24 * escalaTexto).sp,
                    lineHeight = (30 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                Text(
                    text = "Instructor: ${curso.instructor}",
                    fontSize = (16 * escalaTexto).sp,
                    lineHeight = (22 * escalaTexto).sp,
                    color = ColoresMarca.TextoSecundario
                )

                Text(
                    text = curso.descripcion,
                    fontSize = (17 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal,
                    lineHeight = (24 * escalaTexto).sp
                )

                // Tarjeta de progreso del curso
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(
                        if (cursoTerminado) 2.dp else 1.dp,
                        if (cursoTerminado) ColoresMarca.Dorado else ColoresMarca.Borde
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (cursoTerminado) {
                                "¡Curso completado! ($cantidadCompletadas de $totalLecciones lecciones)"
                            } else {
                                "Tu avance: $cantidadCompletadas de $totalLecciones lecciones"
                            },
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = (16 * escalaTexto).sp,
                            color = ColoresMarca.Verde
                        )
                        LinearProgressIndicator(
                            progress = { progreso },
                            color = if (cursoTerminado) ColoresMarca.Dorado else ColoresMarca.Verde,
                            trackColor = ColoresMarca.Borde,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        if (!cursoTerminado) {
                            Text(
                                text = "Al terminarlo ganas una insignia para tu perfil.",
                                fontSize = (14 * escalaTexto).sp,
                                color = ColoresMarca.TextoSecundario
                            )
                        }
                    }
                }

                // Acción principal inteligente: Empezar / Continuar / Repasar
                val textoBotonPrincipal = when {
                    cursoTerminado -> "Repasar curso"
                    cantidadCompletadas > 0 -> "Continuar curso"
                    else -> "Empezar curso"
                }

                Button(
                    onClick = { leccionAbiertaId = siguientePendiente?.id },
                    enabled = leccionesOrdenadas.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColoresMarca.Verde,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.MenuBook,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = textoBotonPrincipal,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                if (cursoTerminado) {
                    Button(
                        onClick = { verCertificado = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColoresMarca.Dorado,
                            contentColor = Color.Black
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.WorkspacePremium,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Ver mi certificado",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }

                // Lista de lecciones en orden: completadas, disponibles y bloqueadas
                Text(
                    text = "Contenido del curso ($totalLecciones lecciones)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (20 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                leccionesOrdenadas.forEach { leccion ->
                    val estaLista = viewModel.claveLeccion(cursoId, leccion.id) in completadas
                    val disponible = viewModel.estaDisponible(curso, leccion)

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(
                            width = if (estaLista) 2.dp else 1.dp,
                            color = if (estaLista) ColoresMarca.Verde else ColoresMarca.Borde
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (disponible) 1f else 0.6f)
                            .clickable(enabled = disponible) { leccionAbiertaId = leccion.id }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when {
                                    estaLista -> Icons.Filled.CheckCircle
                                    disponible -> Icons.Filled.RadioButtonUnchecked
                                    else -> Icons.Filled.Lock
                                },
                                contentDescription = when {
                                    estaLista -> "Completada"
                                    disponible -> "Pendiente"
                                    else -> "Bloqueada"
                                },
                                tint = if (estaLista) ColoresMarca.Verde else ColoresMarca.TextoSecundario,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${leccion.orden}. ${leccion.titulo}",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (17 * escalaTexto).sp,
                                    lineHeight = (23 * escalaTexto).sp,
                                    color = ColoresMarca.TextoPrincipal
                                )
                                Text(
                                    text = when {
                                        estaLista -> "Lección completada · ${leccion.duracion}"
                                        disponible -> "Lectura estimada: ${leccion.duracion}"
                                        else -> "Se abre al completar la lección anterior"
                                    },
                                    fontSize = (15 * escalaTexto).sp,
                                    color = if (estaLista) ColoresMarca.Verde else ColoresMarca.TextoSecundario
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onVolver,
                border = BorderStroke(2.dp, ColoresMarca.Verde),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text(
                    text = "Volver a cursos",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp
                )
            }
        }
    }
    }
}

/** Una pregunta con sus opciones. Al elegir, muestra si acertó y la explicación (sin castigo). */
@Composable
private fun TarjetaPregunta(
    numero: Int,
    pregunta: Pregunta,
    elegida: Int?,
    escala: Float,
    onElegir: (Int) -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "$numero. ${pregunta.texto}",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = (17 * escala).sp,
                lineHeight = (23 * escala).sp,
                color = ColoresMarca.TextoPrincipal
            )

            pregunta.opciones.forEachIndexed { indice, opcion ->
                val respondida = elegida != null
                val esCorrecta = indice == pregunta.correcta
                val colorBorde = when {
                    respondida && esCorrecta -> ColoresMarca.Verde
                    respondida && indice == elegida -> RojoError
                    else -> ColoresMarca.Borde
                }
                OutlinedButton(
                    onClick = { onElegir(indice) },
                    enabled = !respondida,
                    border = BorderStroke(2.dp, colorBorde),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ColoresMarca.TextoPrincipal,
                        disabledContentColor = ColoresMarca.TextoPrincipal
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                ) {
                    Text(
                        text = opcion,
                        fontSize = (16 * escala).sp,
                        lineHeight = (21 * escala).sp,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // La explicación aparece con una animación suave al responder
            AnimatedVisibility(
                visible = elegida != null,
                enter = expandVertically(tween(300)) + fadeIn(tween(300))
            ) {
                if (elegida == null) return@AnimatedVisibility
                val acerto = elegida == pregunta.correcta
                Text(
                    text = if (acerto) "¡Correcto! ${pregunta.explicacion}"
                    else "La respuesta correcta es: ${pregunta.opciones[pregunta.correcta]}. ${pregunta.explicacion}",
                    fontSize = (15 * escala).sp,
                    lineHeight = (21 * escala).sp,
                    fontWeight = FontWeight.Medium,
                    color = if (acerto) ColoresMarca.Verde else RojoError
                )
            }
        }
    }
}

/** Certificado de curso completado, con el nombre del cliente y la fecha. */
@Composable
private fun PantallaCertificado(
    nombre: String,
    curso: String,
    instructor: String,
    fecha: String,
    onVolver: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoVerde(titulo = "MI CERTIFICADO") {}

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(4.dp, ColoresMarca.Dorado),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "MASTER MARTINI",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        letterSpacing = 3.sp,
                        color = ColoresMarca.Verde
                    )
                    Icon(
                        imageVector = Icons.Filled.WorkspacePremium,
                        contentDescription = null,
                        tint = ColoresMarca.Dorado,
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "Certificado de curso completado",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.sp,
                        color = ColoresMarca.TextoSecundario,
                        textAlign = TextAlign.Center
                    )
                    Text(text = "Se otorga a", fontSize = 16.sp, color = ColoresMarca.TextoSecundario)
                    Text(
                        text = nombre,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        color = ColoresMarca.TextoPrincipal,
                        textAlign = TextAlign.Center
                    )
                    Text(text = "por completar el curso", fontSize = 16.sp, color = ColoresMarca.TextoSecundario)
                    Text(
                        text = curso,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        lineHeight = 26.sp,
                        color = ColoresMarca.Verde,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Instructor: $instructor",
                        fontSize = 15.sp,
                        color = ColoresMarca.TextoSecundario,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = fecha,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = ColoresMarca.Cafe
                    )
                }
            }

            Text(
                text = "Puedes sacarle una captura de pantalla para compartirlo o mostrarlo en tu negocio.",
                fontSize = 15.sp,
                color = ColoresMarca.TextoSecundario,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedButton(
                onClick = onVolver,
                border = BorderStroke(2.dp, ColoresMarca.Verde),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Text("Volver al curso", fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 17.sp)
            }
        }
    }
}

/** Aviso al ganar una o más insignias. */
@Composable
private fun DialogoLogros(logros: List<Logro>, onCerrar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCerrar,
        icon = {
            Icon(
                imageVector = Icons.Filled.EmojiEvents,
                contentDescription = null,
                tint = ColoresMarca.Dorado,
                modifier = Modifier.size(48.dp)
            )
        },
        title = {
            Text(
                text = if (logros.size == 1) "¡Ganaste una insignia!" else "¡Ganaste ${logros.size} insignias!",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                logros.forEach { logro ->
                    Text(
                        text = logro.titulo,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = ColoresMarca.Verde
                    )
                    Text(text = logro.descripcion, fontSize = 16.sp)
                }
                Text(
                    text = "La puedes ver en tu perfil.",
                    fontSize = 15.sp,
                    color = ColoresMarca.TextoSecundario
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onCerrar,
                colors = ButtonDefaults.buttonColors(containerColor = ColoresMarca.Verde),
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Text("Aceptar", fontSize = 17.sp)
            }
        },
        containerColor = Color.White
    )
}
