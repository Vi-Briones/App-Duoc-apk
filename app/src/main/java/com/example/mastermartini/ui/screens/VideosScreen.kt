package com.example.mastermartini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.ui.components.TarjetaVideo
import com.example.mastermartini.viewmodel.VideosViewModel

/** Lista de videos con buscador. */
@Composable
fun VideosScreen(
    onVideoClick: (Int) -> Unit,
    onVolverMenu: () -> Unit,
    viewModel: VideosViewModel = viewModel()
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoVerde(titulo = "VIDEO RECETAS") {
            TextField(
                value = viewModel.busqueda,
                onValueChange = { viewModel.cambiarBusqueda(it) },
                placeholder = {
                    Text(
                        text = "Buscar por nombre o categoría",
                        color = ColoresMarca.TextoSecundario
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = ColoresMarca.TextoSecundario
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = ColoresMarca.TextoPrincipal,
                    unfocusedTextColor = ColoresMarca.TextoPrincipal,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        val videos = viewModel.videosFiltrados

        Box(modifier = Modifier.weight(1f)) {
            if (videos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No encontramos videos para \"${viewModel.busqueda}\"",
                        style = MaterialTheme.typography.bodyLarge,
                        color = ColoresMarca.TextoPrincipal,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(videos, key = { it.id }) { video ->
                        TarjetaVideo(
                            video = video,
                            guardado = viewModel.estaGuardado(video.id),
                            onAlternarGuardado = { viewModel.alternarGuardado(video.id) },
                            onClick = { onVideoClick(video.id) }
                        )
                    }
                }
            }
        }

        // Botón principal fijo abajo para volver al menú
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
                    text = "Volver al menú principal",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp
                )
            }
        }
    }
}