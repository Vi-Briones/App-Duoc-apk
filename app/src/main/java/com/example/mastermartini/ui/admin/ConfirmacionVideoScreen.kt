package com.example.mastermartini.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.ImagenMiniatura
import com.example.mastermartini.ui.components.MarcoImagen

/** Confirmación después de publicar: miniatura, título y acceso al catálogo. */
@Composable
fun ConfirmacionVideoScreen(
    videoId: Long,
    onVolver: () -> Unit,
    onVerCatalogo: () -> Unit
) {
    val video = CatalogoVideosRepository.obtenerPorId(videoId)
    if (video == null) {
        // Si la app se reinició, el catálogo en memoria aún no se carga: volver
        LaunchedEffect(Unit) { onVolver() }
        return
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Listo", onVolver = onVolver)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Icon(
                Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = ColoresMarca.Verde,
                modifier = Modifier.size(72.dp)
            )
            Text(
                "Video publicado en el catálogo",
                style = MaterialTheme.typography.headlineMedium,
                color = ColoresMarca.Verde,
                textAlign = TextAlign.Center
            )
            MarcoImagen { ImagenMiniatura(video.miniatura) }
            Text(
                video.titulo,
                style = MaterialTheme.typography.titleLarge,
                color = ColoresMarca.TextoPrincipal,
                textAlign = TextAlign.Center
            )
        }

        Column(Modifier.padding(16.dp)) {
            BotonPrincipal(texto = "Ver en el catálogo", icono = Icons.Filled.VideoLibrary, onClick = onVerCatalogo)
        }
    }
}
