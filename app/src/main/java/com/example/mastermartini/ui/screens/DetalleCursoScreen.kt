package com.example.mastermartini.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.RadioButtonUnchecked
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.model.Leccion
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.ControlTamanoTexto
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.viewmodel.CursosViewModel

@Composable
fun DetalleCursoScreen(
    cursoId: String,
    onVolver: () -> Unit,
    viewModel: CursosViewModel = viewModel()
) {
    val curso = viewModel.obtenerCursoPorId(cursoId)
    val leccionesOrdenadas = remember(curso) {
        curso?.lecciones?.sortedBy { it.orden }.orEmpty()
    }
    val completadas by viewModel.leccionesCompletadas.collectAsState()

    var leccionAbierta by remember { mutableStateOf<Leccion?>(null) }
    var escalaTexto by remember { mutableFloatStateOf(1.0f) }

    val totalLecciones = leccionesOrdenadas.size

    // Si hay una lección abierta, el botón "Atrás" del teléfono vuelve al detalle del curso
    BackHandler(enabled = leccionAbierta != null) {
        leccionAbierta = null
    }

    // Vista a pantalla completa cuando el usuario abre una lección
    val actual = leccionAbierta
    if (actual != null) {
        val indiceActual = leccionesOrdenadas.indexOfFirst { it.id == actual.id }
        val siguiente = leccionesOrdenadas.getOrNull(indiceActual + 1)
        val scrollLectura = rememberScrollState()

        // Vuelve arriba automáticamente al pasar a la siguiente lección
        LaunchedEffect(actual.id) {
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

                // Acción principal: marcar completada y pasar a la siguiente
                Button(
                    onClick = {
                        viewModel.marcarLeccionCompletada(cursoId, actual.id)
                        leccionAbierta = siguiente
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColoresMarca.Verde,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Text(
                        text = if (siguiente != null) "Completar y seguir" else "Finalizar curso",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                OutlinedButton(
                    onClick = { leccionAbierta = null },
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
        return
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
                    text = "GUÍA PRÁCTICA DE LECTURA · NIVEL ${curso.nivel.uppercase()}",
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
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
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
                            color = ColoresMarca.Verde,
                            trackColor = ColoresMarca.Borde,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    }
                }

                // Acción principal inteligente: Empezar / Continuar / Repasar
                val textoBotonPrincipal = when {
                    cursoTerminado -> "Repasar curso"
                    cantidadCompletadas > 0 -> "Continuar curso"
                    else -> "Empezar curso"
                }

                Button(
                    onClick = { leccionAbierta = siguientePendiente },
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
                        imageVector = Icons.Filled.MenuBook,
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

                // Lista de lecciones en orden con estado de completado
                Text(
                    text = "Contenido del curso ($totalLecciones lecciones)",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (20 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                leccionesOrdenadas.forEach { leccion ->
                    val estaLista = viewModel.claveLeccion(cursoId, leccion.id) in completadas

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(
                            width = if (estaLista) 2.dp else 1.dp,
                            color = if (estaLista) ColoresMarca.Verde else ColoresMarca.Borde
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { leccionAbierta = leccion }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (estaLista) {
                                    Icons.Filled.CheckCircle
                                } else {
                                    Icons.Filled.RadioButtonUnchecked
                                },
                                contentDescription = if (estaLista) "Completada" else "Pendiente",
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
                                    text = if (estaLista) {
                                        "Lectura completada · ${leccion.duracion}"
                                    } else {
                                        "Lectura estimada: ${leccion.duracion}"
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