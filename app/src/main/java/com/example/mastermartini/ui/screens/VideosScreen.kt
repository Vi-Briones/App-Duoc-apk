package com.example.mastermartini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import com.example.mastermartini.ui.components.AvisoDestacado
import com.example.mastermartini.ui.components.BotonSecundario
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.ui.components.BotonGuardar
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.IconoPlay
import com.example.mastermartini.ui.components.ImagenMiniatura
import com.example.mastermartini.ui.components.TarjetaCatalogo
import com.example.mastermartini.viewmodel.VideosViewModel

/** Catálogo de videos publicados por Master Martini, con búsqueda y botón de guardar. */
@Composable
fun VideosScreen(
    onVideoCatalogoClick: (Long) -> Unit,
    onVolverMenu: () -> Unit,
    viewModel: VideosViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Videos", textoVolver = "Volver al menú", onVolver = onVolverMenu) {
            TextField(
                value = viewModel.busqueda,
                onValueChange = { viewModel.cambiarBusqueda(it) },
                placeholder = { Text("Buscar por nombre o categoría") },
                leadingIcon = {
                    Icon(Icons.Filled.Search, contentDescription = null, tint = ColoresMarca.TextoSecundario)
                },
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge,
                shape = RoundedCornerShape(14.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Catálogo: se pide al entrar
        LaunchedEffect(Unit) { viewModel.recargar() }

        val videos = viewModel.videosFiltrados

        val error = viewModel.errorCarga
        if (viewModel.cargando && videos.isEmpty()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                CircularProgressIndicator(color = ColoresMarca.Verde, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(12.dp))
                Text("Cargando videos…", style = MaterialTheme.typography.bodyLarge)
            }
        } else if (error != null) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AvisoDestacado(error)
                BotonSecundario(texto = "Reintentar", icono = Icons.Filled.Refresh, onClick = { viewModel.recargar() })
            }
        }

        if (videos.isEmpty() && !viewModel.cargando && error == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (viewModel.busqueda.isBlank()) "Aún no hay videos publicados."
                    else "No encontramos videos para \"${viewModel.busqueda}\"",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Los más nuevos primero
                items(videos, key = { it.id }) { video ->
                    TarjetaCatalogo(
                        titulo = video.titulo,
                        categoria = video.categoria,
                        onVer = { onVideoCatalogoClick(video.id) },
                        miniatura = {
                            Box(contentAlignment = Alignment.Center) {
                                ImagenMiniatura(video.miniatura)
                                IconoPlay()
                            }
                        },
                        extra = {
                            BotonGuardar(
                                guardado = viewModel.estaGuardado(video.id),
                                onClick = { viewModel.alternarGuardado(video.id) }
                            )
                        }
                    )
                }
            }
        }
    }
}
