package com.example.mastermartini.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.example.mastermartini.data.remoto.ApiException
import kotlinx.coroutines.launch
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.model.VideoCatalogo
import com.example.mastermartini.ui.components.AvisoDestacado
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.BotonSecundario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.ImagenMiniatura
import com.example.mastermartini.ui.components.Poppins

/** Catálogo de gestión (solo administrador): videos publicados con sus acciones. */
@Composable
fun CatalogoAdminScreen(
    onVerVideoCatalogo: (Long) -> Unit,
    onActualizarEnlace: (Long) -> Unit,
    onPublicar: () -> Unit
) {
    val videosPrueba = CatalogoVideosRepository.obtenerVideos()
    var porQuitar by remember { mutableStateOf<VideoCatalogo?>(null) }
    var quitando by remember { mutableStateOf(false) }
    var errorAccion by remember { mutableStateOf<String?>(null) }
    val alcance = rememberCoroutineScope()
    // Catálogo del backend: se pide al entrar
    LaunchedEffect(Unit) { CatalogoVideosRepository.recargar() }

    Column(
        Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Catálogo de videos", onVolver = null)

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item { TituloSeccion("Videos publicados") }
            val errorCarga = CatalogoVideosRepository.error
            when {
                CatalogoVideosRepository.cargando && videosPrueba.isEmpty() -> item {
                    Text("Cargando videos…", style = MaterialTheme.typography.bodyLarge)
                }
                errorCarga != null -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvisoDestacado(errorCarga)
                        BotonSecundario(texto = "Reintentar", icono = Icons.Filled.Refresh, onClick = {
                            alcance.launch { CatalogoVideosRepository.recargar() }
                        })
                    }
                }
                videosPrueba.isEmpty() -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvisoDestacado("Aún no hay videos publicados. Sube el primero desde la galería.")
                        BotonPrincipal(texto = "Publicar video", icono = Icons.Filled.Publish, onClick = onPublicar)
                    }
                }
            }
            errorAccion?.let { mensaje -> item { AvisoDestacado(mensaje) } }
            items(videosPrueba, key = { "prueba-${it.id}" }) { video ->
                FilaVideo(
                    miniatura = { ImagenMiniatura(video.miniatura) },
                    titulo = video.titulo,
                    detalle = video.categoria,
                    etiqueta = "En línea · ${video.vistas} vistas",
                    onQuitar = { porQuitar = video }
                ) {
                    BotonPrincipal(texto = "Ver video", icono = Icons.Filled.PlayArrow, onClick = { onVerVideoCatalogo(video.id) })
                    BotonSecundario(texto = "Editar o reemplazar", icono = Icons.Filled.Edit, onClick = { onActualizarEnlace(video.id) })
                }
            }

        }
    }

    porQuitar?.let { video ->
        AlertDialog(
            onDismissRequest = { porQuitar = null },
            title = { Text("¿Quitar este video?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "«${video.titulo}» dejará de aparecer en el catálogo para todos los clientes.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(enabled = !quitando, onClick = {
                    quitando = true
                    errorAccion = null
                    alcance.launch {
                        try {
                            CatalogoVideosRepository.quitar(video.id)
                        } catch (e: ApiException) {
                            errorAccion = e.message
                        } finally {
                            quitando = false
                            porQuitar = null
                        }
                    }
                }) { Text(if (quitando) "Quitando…" else "Quitar", color = MaterialTheme.colorScheme.error, fontSize = 18.sp) }
            },
            dismissButton = {
                TextButton(onClick = { porQuitar = null }) { Text("Cancelar", color = ColoresMarca.Verde, fontSize = 18.sp) }
            },
            containerColor = Color.White
        )
    }
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleLarge, color = ColoresMarca.TextoPrincipal)
}

/** Fila de gestión: miniatura pequeña, título, etiqueta de estado, papelera opcional y acciones. */
@Composable
private fun FilaVideo(
    miniatura: @Composable () -> Unit,
    titulo: String,
    detalle: String,
    etiqueta: String,
    onQuitar: (() -> Unit)?,
    acciones: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .width(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                ) { miniatura() }
                Column(
                    Modifier
                        .weight(1f)
                        .padding(start = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(titulo, fontFamily = Poppins, fontSize = 18.sp, lineHeight = 22.sp, color = ColoresMarca.TextoPrincipal)
                    Text(detalle, style = MaterialTheme.typography.bodyMedium, color = ColoresMarca.Cafe)
                    Text(
                        etiqueta,
                        color = Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .background(ColoresMarca.Verde, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 2.dp)
                    )
                }
                if (onQuitar != null) {
                    IconButton(onClick = onQuitar, modifier = Modifier.size(52.dp)) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = "Quitar «$titulo» del catálogo",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
            acciones()
        }
    }
}
