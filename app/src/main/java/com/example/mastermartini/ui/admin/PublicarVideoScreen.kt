package com.example.mastermartini.ui.admin

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.data.remoto.ApiException
import com.example.mastermartini.model.MiniaturaCatalogo
import com.example.mastermartini.model.MiniaturaPredeterminada
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.mastermartini.ui.components.AvisoDestacado
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.BotonSecundario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.ImagenMiniatura
import com.example.mastermartini.ui.components.MarcoImagen

/** Deben coincidir con contenido-service (ReglasVideo.PATRON_CATEGORIA). */
private val Categorias = listOf(
    "Tortas y pasteles",
    "Queques y bizcochos",
    "Postres y flanes",
    "Tartas y kuchenes",
    "Galletas y alfajores",
    "Chocolatería",
    "Cremas y rellenos",
    "Masas de hoja",
    "Panadería",
    "Decoración",
    "Otro"
)

private data class OpcionMiniatura(@param:DrawableRes val id: Int, val nombre: String)

private val MiniaturasDisponibles =
    MiniaturaPredeterminada.entries.map { OpcionMiniatura(it.drawable, it.nombre) }

/** Nombre y tamaño del archivo elegido, para mostrarlo en el formulario. */
private data class InfoArchivo(val nombre: String, val bytes: Long)

/**
 * Formulario "Publicar video": el video (MP4) se elige de la galería, se sube directo a
 * Amazon S3 con una URL prefirmada y se registra en el backend.
 * Si [videoIdEditar] no es null, edita ese video (el archivo solo cambia si se elige otro).
 */
@Composable
fun PublicarVideoScreen(
    videoIdEditar: Long?,
    onVolver: (() -> Unit)?,
    onPublicado: (Long) -> Unit
) {
    val existente = remember(videoIdEditar) { videoIdEditar?.let { CatalogoVideosRepository.obtenerPorId(it) } }
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()

    var titulo by rememberSaveable { mutableStateOf(existente?.titulo.orEmpty()) }
    var descripcion by rememberSaveable { mutableStateOf(existente?.descripcion.orEmpty()) }
    // Si el video tiene una categoría antigua que ya no está en la lista, se pide elegir otra
    var categoria by rememberSaveable { mutableStateOf(existente?.categoria?.takeIf { it in Categorias } ?: "") }
    var miniaturaRecurso by rememberSaveable {
        mutableIntStateOf((existente?.miniatura as? MiniaturaCatalogo.Recurso)?.id ?: MiniaturasDisponibles.first().id)
    }
    var miniaturaGaleria by rememberSaveable { mutableStateOf<Uri?>(null) }
    // Al editar, la miniatura solo se envía si el administrador la cambia.
    var miniaturaCambiada by rememberSaveable { mutableStateOf(existente == null) }
    var videoElegido by rememberSaveable { mutableStateOf<Uri?>(null) }
    var validar by rememberSaveable { mutableStateOf(false) }

    var publicando by remember { mutableStateOf(false) }
    var progreso by remember { mutableFloatStateOf(0f) }
    var errorEnvio by remember { mutableStateOf<String?>(null) }
    BackHandler(enabled = publicando) { /* no salir a mitad de la subida */ }

    val elegirFoto = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) {
            miniaturaGaleria = uri
            miniaturaCambiada = true
        }
    }
    val elegirVideo = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) videoElegido = uri
    }
    val infoVideo by produceState<InfoArchivo?>(null, videoElegido) {
        value = videoElegido?.let { leerInfo(contexto.contentResolver, it) }
    }

    val miniatura: MiniaturaCatalogo = when {
        miniaturaGaleria != null -> MiniaturaCatalogo.Galeria(miniaturaGaleria!!)
        !miniaturaCambiada && existente != null -> existente.miniatura
        else -> MiniaturaCatalogo.Recurso(miniaturaRecurso)
    }
    val errorTitulo = if (titulo.isBlank()) "Escribe un título." else null
    val errorCategoria = if (categoria.isBlank()) "Elige una categoría." else null
    val errorVideo = if (existente == null && videoElegido == null) "Elige el video (MP4) de la galería." else null

    Column(
        Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(
            titulo = if (existente != null) "Editar video" else "Publicar video",
            onVolver = if (publicando) null else onVolver
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            AvisoDestacado(
                if (existente != null) "Cambia lo que necesites. Si no eliges otro video, se mantiene el actual."
                else "Al publicarlo, el video queda en línea y disponible para todos los clientes."
            )

            CampoTexto(
                valor = titulo,
                onCambio = { titulo = it },
                etiqueta = "Título",
                error = errorTitulo.takeIf { validar },
                lineasMax = 2
            )
            CampoTexto(
                valor = descripcion,
                onCambio = { descripcion = it },
                etiqueta = "Descripción breve",
                lineasMax = 4
            )

            // Categoría: opciones grandes, fáciles de tocar
            Seccion("Categoría")
            Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Categorias.forEach { opcion ->
                    val seleccionada = categoria == opcion
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (seleccionada) ColoresMarca.Verde.copy(alpha = 0.1f) else Color.White)
                            .border(
                                BorderStroke(2.dp, if (seleccionada) ColoresMarca.Verde else ColoresMarca.Borde),
                                RoundedCornerShape(14.dp)
                            )
                            .selectable(selected = seleccionada, role = Role.RadioButton) { categoria = opcion }
                            .padding(horizontal = 12.dp)
                    ) {
                        RadioButton(
                            selected = seleccionada,
                            onClick = null,
                            colors = RadioButtonDefaults.colors(selectedColor = ColoresMarca.Verde)
                        )
                        Text(opcion, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
            if (validar && errorCategoria != null) TextoError(errorCategoria)

            // Video desde la galería
            Seccion("Video (MP4)")
            val info = infoVideo
            Text(
                text = when {
                    info != null -> "Elegido: ${info.nombre}" + (if (info.bytes > 0) " · ${formatoTamano(info.bytes)}" else "")
                    existente != null -> "Se mantiene el video actual."
                    else -> "Aún no eliges un video."
                },
                style = MaterialTheme.typography.bodyLarge,
                color = ColoresMarca.TextoPrincipal
            )
            BotonSecundario(
                texto = if (videoElegido != null) "Cambiar video" else "Elegir video de la galería",
                icono = Icons.Filled.VideoLibrary,
                onClick = {
                    elegirVideo.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                }
            )
            if (validar && errorVideo != null) TextoError(errorVideo)

            // Miniatura con vista previa
            Seccion("Miniatura")
            MarcoImagen { ImagenMiniatura(miniatura) }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniaturasDisponibles.forEach { opcion ->
                    val seleccionada = miniaturaCambiada && miniaturaGaleria == null && miniaturaRecurso == opcion.id
                    OpcionImagen(
                        opcion = opcion,
                        seleccionada = seleccionada,
                        onClick = {
                            miniaturaRecurso = opcion.id
                            miniaturaGaleria = null
                            miniaturaCambiada = true
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            BotonSecundario(
                texto = if (miniaturaGaleria != null) "Cambiar foto de la galería" else "Elegir foto de la galería",
                icono = Icons.Filled.PhotoLibrary,
                onClick = {
                    elegirFoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            )
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (publicando) {
                // Progreso real de la subida a S3 (bytes enviados / tamaño del archivo)
                Text(
                    text = if (videoElegido != null) "Subiendo video… ${(progreso * 100).toInt()} %" else "Guardando cambios…",
                    style = MaterialTheme.typography.titleMedium,
                    color = ColoresMarca.Verde
                )
                LinearProgressIndicator(
                    progress = { progreso },
                    color = ColoresMarca.Verde,
                    trackColor = ColoresMarca.Borde,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                )
            }
            errorEnvio?.let { TextoError(it) }
            BotonPrincipal(
                texto = when {
                    publicando -> "Espera, por favor…"
                    existente != null -> "Guardar cambios"
                    else -> "Publicar video"
                },
                icono = Icons.Filled.Publish,
                habilitado = !publicando,
                onClick = {
                    validar = true
                    if (errorTitulo != null || errorCategoria != null || errorVideo != null) return@BotonPrincipal
                    val datos = CatalogoVideosRepository.DatosVideo(
                        titulo = titulo.trim(),
                        descripcion = descripcion.trim(),
                        categoria = categoria,
                        miniaturaPredeterminada = MiniaturaPredeterminada.deDrawable(miniaturaRecurso),
                        fotoGaleria = miniaturaGaleria,
                        incluirMiniatura = miniaturaCambiada
                    )
                    publicando = true
                    progreso = 0f
                    errorEnvio = null
                    alcance.launch {
                        try {
                            val resultado = if (existente != null) {
                                CatalogoVideosRepository.actualizar(
                                    contexto.contentResolver, existente.id, datos, videoElegido
                                ) { progreso = it }
                            } else {
                                CatalogoVideosRepository.publicar(
                                    contexto.contentResolver, datos, videoElegido!!
                                ) { progreso = it }
                            }
                            onPublicado(resultado.id)
                        } catch (e: ApiException) {
                            errorEnvio = e.message
                        } finally {
                            publicando = false
                        }
                    }
                }
            )
        }
    }
}

private suspend fun leerInfo(resolver: ContentResolver, uri: Uri): InfoArchivo? = withContext(Dispatchers.IO) {
    runCatching {
        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
            if (!c.moveToFirst()) return@use null
            InfoArchivo(
                nombre = c.getString(0) ?: "video.mp4",
                bytes = if (c.isNull(1)) -1L else c.getLong(1)
            )
        }
    }.getOrNull()
}

private fun formatoTamano(bytes: Long): String {
    val mb = bytes / (1024.0 * 1024.0)
    return if (mb >= 1) String.format(java.util.Locale.forLanguageTag("es-CL"), "%.1f MB", mb)
    else "${bytes / 1024} KB"
}

@Composable
private fun Seccion(texto: String) {
    Text(texto, style = MaterialTheme.typography.titleLarge, color = ColoresMarca.TextoPrincipal)
}

@Composable
private fun TextoError(texto: String) {
    Text(texto, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    error: String? = null,
    ayuda: String? = null,
    lineasMax: Int = 1,
    teclado: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        isError = error != null,
        supportingText = (error ?: ayuda)?.let { texto -> { Text(texto, style = MaterialTheme.typography.bodyMedium) } },
        maxLines = lineasMax,
        singleLine = lineasMax == 1,
        textStyle = MaterialTheme.typography.bodyLarge,
        shape = RoundedCornerShape(14.dp),
        keyboardOptions = KeyboardOptions(
            keyboardType = teclado,
            capitalization = if (teclado == KeyboardType.Uri) KeyboardCapitalization.None else KeyboardCapitalization.Sentences,
            autoCorrectEnabled = teclado != KeyboardType.Uri,
            imeAction = ImeAction.Next
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = ColoresMarca.Verde,
            focusedLabelColor = ColoresMarca.Verde
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun OpcionImagen(
    opcion: OpcionMiniatura,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(
                BorderStroke(if (seleccionada) 4.dp else 1.dp, if (seleccionada) ColoresMarca.Dorado else ColoresMarca.Borde),
                RoundedCornerShape(14.dp)
            )
            .background(Color.White)
            .clickable(role = Role.RadioButton, onClickLabel = "Elegir ${opcion.nombre}", onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box {
            Image(
                painter = painterResource(opcion.id),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            )
            if (seleccionada) {
                Icon(
                    Icons.Filled.CheckCircle,
                    contentDescription = "Seleccionada",
                    tint = ColoresMarca.Verde,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .background(Color.White, CircleShape)
                )
            }
        }
        Text(opcion.nombre, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(6.dp))
    }
}
