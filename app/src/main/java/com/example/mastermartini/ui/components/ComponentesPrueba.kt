package com.example.mastermartini.ui.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.model.MiniaturaCatalogo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Encabezado verde con botón "Volver" grande a la izquierda y el título debajo.
 * Si [onVolver] es null (secciones de la barra inferior), no muestra el botón.
 */
@Composable
fun EncabezadoConVolver(
    titulo: String,
    textoVolver: String = "Volver",
    onVolver: (() -> Unit)?,
    contenido: @Composable ColumnScope.() -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = ColoresMarca.Verde,
                shape = RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp)
            )
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (onVolver != null) {
            OutlinedButton(
                onClick = onVolver,
                border = BorderStroke(2.dp, Color.White),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(textoVolver, style = MaterialTheme.typography.titleMedium)
            }
        }
        Text(
            text = titulo,
            color = Color.White,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 26.sp,
            lineHeight = 32.sp
        )
        FranjaItaliana()
        contenido()
    }
}

/** Botón principal de cada pantalla: verde, ancho completo y alto. */
@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    habilitado: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ColoresMarca.Verde,
            contentColor = Color.White
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(Modifier.width(10.dp))
        }
        Text(texto, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, textAlign = TextAlign.Center)
    }
}

/** Botón secundario con borde verde. */
@Composable
fun BotonSecundario(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    colorContenido: Color = ColoresMarca.Verde
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(2.dp, colorContenido),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = colorContenido),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        if (icono != null) {
            Icon(icono, contentDescription = null, modifier = Modifier.size(24.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(texto, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

/** Imagen de miniatura (drawable o galería) en 16:9. */
@Composable
fun ImagenMiniatura(miniatura: MiniaturaCatalogo, modifier: Modifier = Modifier) {
    val base = modifier
        .fillMaxWidth()
        .aspectRatio(16f / 9f)
        .background(Brush.verticalGradient(listOf(ColoresMarca.Verde, ColoresMarca.VerdeOscuro)))
    when (miniatura) {
        is MiniaturaCatalogo.Recurso -> Image(
            painter = painterResource(miniatura.id),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = base
        )
        is MiniaturaCatalogo.Galeria -> {
            val imagen = rememberImagenGaleria(miniatura.uri)
            if (imagen != null) {
                Image(imagen, contentDescription = null, contentScale = ContentScale.Crop, modifier = base)
            } else {
                Box(base)
            }
        }
        is MiniaturaCatalogo.Remota -> {
            val imagen = rememberImagenRemota(miniatura.url)
            if (imagen != null) {
                Image(imagen, contentDescription = null, contentScale = ContentScale.Crop, modifier = base)
            } else {
                Box(base)
            }
        }
    }
}

/** Descarga una foto desde su URL prefirmada de S3 (HTTPS), reducida, en un hilo de fondo. */
@Composable
fun rememberImagenRemota(url: String): ImageBitmap? {
    val imagen by produceState<ImageBitmap?>(null, url) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bytes = (java.net.URL(url).openConnection() as java.net.HttpURLConnection).run {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    try {
                        inputStream.use { it.readBytes() }
                    } finally {
                        disconnect()
                    }
                }
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opciones)
                var muestra = 1
                while (maxOf(opciones.outWidth, opciones.outHeight) / muestra > 1280) muestra *= 2
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size, BitmapFactory.Options().apply { inSampleSize = muestra })
                    ?.asImageBitmap()
            }.getOrNull()
        }
    }
    return imagen
}

/** Lee una imagen de la galería reducida (máx. ~1280 px) en un hilo de fondo. */
@Composable
private fun rememberImagenGaleria(uri: Uri): ImageBitmap? {
    val resolver = LocalContext.current.contentResolver
    val imagen by produceState<ImageBitmap?>(null, uri) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val opciones = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
                var muestra = 1
                while (maxOf(opciones.outWidth, opciones.outHeight) / muestra > 1280) muestra *= 2
                val finales = BitmapFactory.Options().apply { inSampleSize = muestra }
                resolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, finales)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }
    return imagen
}

/**
 * Tarjeta del catálogo de videos: miniatura amplia, título legible y botón "Ver video".
 * [miniatura] dibuja la imagen; [extra] permite agregar algo junto al título (ej. guardar).
 */
@Composable
fun TarjetaCatalogo(
    titulo: String,
    categoria: String?,
    onVer: () -> Unit,
    miniatura: @Composable () -> Unit,
    extra: @Composable () -> Unit = {}
) {
    Card(
        onClick = onVer,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(Modifier.clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))) {
            miniatura()
        }
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = titulo,
                        color = ColoresMarca.TextoPrincipal,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        lineHeight = 27.sp
                    )
                    if (!categoria.isNullOrBlank()) {
                        Text(categoria, color = ColoresMarca.Cafe, style = MaterialTheme.typography.bodyLarge)
                    }
                }
                extra()
            }
            BotonPrincipal(texto = "Ver video", onClick = onVer, icono = Icons.Filled.PlayArrow)
        }
    }
}

/** Aviso destacado (fondo dorado suave) para mensajes importantes. */
@Composable
fun AvisoDestacado(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        color = ColoresMarca.TextoPrincipal,
        style = MaterialTheme.typography.bodyLarge,
        modifier = modifier
            .fillMaxWidth()
            .background(ColoresMarca.Dorado.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
            .padding(16.dp)
    )
}

/** Contenedor de imagen con esquinas redondeadas. */
@Composable
fun MarcoImagen(contenido: @Composable () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
    ) { contenido() }
}
