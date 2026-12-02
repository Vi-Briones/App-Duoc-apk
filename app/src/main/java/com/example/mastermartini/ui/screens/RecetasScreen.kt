package com.example.mastermartini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.model.Receta
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.viewmodel.RecetasViewModel

@Composable
fun RecetasScreen(
    onRecetaClick: (String) -> Unit,
    onVolverMenu: () -> Unit,
    viewModel: RecetasViewModel = viewModel()
) {
    val busqueda by viewModel.busqueda.collectAsState()
    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoVerde(titulo = "RECETAS") {}

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Buscador amplio y legible
            OutlinedTextField(
                value = busqueda,
                onValueChange = { viewModel.actualizarBusqueda(it) },
                placeholder = {
                    Text(
                        text = "Buscar receta o categoría...",
                        fontSize = 16.sp,
                        color = ColoresMarca.TextoSecundario
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = "Buscar",
                        tint = ColoresMarca.Verde
                    )
                },
                trailingIcon = {
                    if (busqueda.isNotBlank()) {
                        IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = ColoresMarca.TextoSecundario
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = ColoresMarca.Verde,
                    unfocusedBorderColor = ColoresMarca.Borde,
                    focusedTextColor = ColoresMarca.TextoPrincipal,
                    unfocusedTextColor = ColoresMarca.TextoPrincipal
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Manejo de estados: Cargando, Error, Vacío y Éxito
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
                                text = "Cargando recetas...",
                                fontSize = 17.sp,
                                color = ColoresMarca.TextoPrincipal
                            )
                        }
                    }
                }

                is EstadoContenido.Error -> {
                    TarjetaEstadoRecetas(
                        titulo = "Ocurrió un problema",
                        mensaje = actual.mensaje,
                        textoBoton = "Reintentar",
                        onAccion = { viewModel.cargarRecetas() }
                    )
                }

                is EstadoContenido.Vacio -> {
                    TarjetaEstadoRecetas(
                        titulo = "No encontramos recetas",
                        mensaje = "Prueba con otra palabra o limpia el buscador para ver todas.",
                        textoBoton = "Ver todas las recetas",
                        onAccion = { viewModel.actualizarBusqueda("") }
                    )
                }

                is EstadoContenido.Exito -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(actual.datos, key = { it.id }) { receta ->
                            TarjetaReceta(
                                receta = receta,
                                onClick = { onRecetaClick(receta.id) }
                            )
                        }
                    }
                }
            }
        }

        // Botón principal para volver al menú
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
private fun TarjetaReceta(
    receta: Receta,
    onClick: () -> Unit
) {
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
                painter = painterResource(id = receta.imagenRes),
                contentDescription = receta.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = receta.categoria.uppercase(),
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
                Text(
                    text = receta.titulo,
                    color = ColoresMarca.TextoPrincipal,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = ColoresMarca.TextoSecundario,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${receta.tiempoPreparacion} · Dificultad: ${receta.dificultad}",
                        color = ColoresMarca.TextoSecundario,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaEstadoRecetas(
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