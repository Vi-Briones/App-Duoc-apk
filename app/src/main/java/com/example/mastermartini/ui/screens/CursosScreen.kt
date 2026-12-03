package com.example.mastermartini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.model.Curso
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.ui.draw.clip
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.viewmodel.CursosViewModel

@Composable
fun CursosScreen(
    onCursoClick: (String) -> Unit,
    onVolverMenu: () -> Unit,
    viewModel: CursosViewModel = viewModel()
) {
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoVerde(titulo = "CURSOS") {}

        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            when (val actual = estado) {
                is EstadoContenido.Cargando -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = ColoresMarca.Verde)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Cargando cursos...",
                                fontSize = 17.sp,
                                color = ColoresMarca.TextoPrincipal
                            )
                        }
                    }
                }

                is EstadoContenido.Error -> {
                    TarjetaEstadoCursos(
                        titulo = "Ocurrió un problema",
                        mensaje = actual.mensaje,
                        textoBoton = "Reintentar",
                        onAccion = { viewModel.cargarCursos() }
                    )
                }

                is EstadoContenido.Vacio -> {
                    TarjetaEstadoCursos(
                        titulo = "Sin cursos disponibles",
                        mensaje = "Pronto agregaremos nuevos cursos para tu negocio.",
                        textoBoton = "Actualizar",
                        onAccion = { viewModel.cargarCursos() }
                    )
                }

                is EstadoContenido.Exito -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(actual.datos, key = { it.id }) { curso ->
                            TarjetaCurso(
                                curso = curso,
                                completadas = viewModel.completadasDe(curso),
                                onClick = { onCursoClick(curso.id) }
                            )
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Button(
                onClick = onVolverMenu,
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColoresMarca.Verde,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Volver al menú",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
private fun TarjetaCurso(
    curso: Curso,
    completadas: Int,
    onClick: () -> Unit
) {
    val total = curso.lecciones.size
    val terminado = total > 0 && completadas == total
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column {
            Image(
                painter = painterResource(id = curso.imagenRes),
                contentDescription = curso.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "NIVEL ${curso.nivel.uppercase()} · ${curso.lecciones.size} LECCIONES",
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = curso.titulo,
                    color = ColoresMarca.TextoPrincipal,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text(
                    text = curso.instructor,
                    color = ColoresMarca.TextoSecundario,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                // Avance del cliente en este curso
                Text(
                    text = when {
                        terminado -> "Curso completado · insignia ganada"
                        completadas > 0 -> "Tu avance: $completadas de $total lecciones"
                        else -> "Aún no lo empiezas"
                    },
                    color = if (terminado) ColoresMarca.Cafe else ColoresMarca.Verde,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { if (total > 0) completadas.toFloat() / total else 0f },
                    color = if (terminado) ColoresMarca.Dorado else ColoresMarca.Verde,
                    trackColor = ColoresMarca.Borde,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            }
        }
    }
}

@Composable
private fun TarjetaEstadoCursos(
    titulo: String,
    mensaje: String,
    textoBoton: String,
    onAccion: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = titulo,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = ColoresMarca.TextoPrincipal,
                textAlign = TextAlign.Center
            )
            Text(
                text = mensaje,
                fontSize = 16.sp,
                color = ColoresMarca.TextoSecundario,
                textAlign = TextAlign.Center
            )
            OutlinedButton(
                onClick = onAccion,
                border = BorderStroke(2.dp, ColoresMarca.Verde),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = textoBoton,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp
                )
            }
        }
    }
}