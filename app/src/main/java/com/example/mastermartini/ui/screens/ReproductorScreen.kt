package com.example.mastermartini.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.annotation.OptIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView
import com.example.mastermartini.ui.components.BotonGuardarGrande
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.BotonSecundario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.viewmodel.ReproductorViewModel

/**
 * Reproductor dentro de la app (Media3 / ExoPlayer) para los videos del catálogo.
 * [onActualizarEnlace] solo lo recibe el administrador (botón "Reemplazar el video").
 */
@Composable
fun ReproductorScreen(
    videoPruebaId: Long,
    onVolver: () -> Unit,
    viewModel: ReproductorViewModel = viewModel(),
    onActualizarEnlace: ((Long) -> Unit)? = null
) {
    // Carga el video al entrar
    LaunchedEffect(videoPruebaId) { viewModel.cargarVideoCatalogo(videoPruebaId) }

    // Pausa el video si la app pasa a segundo plano (pero no al girar)
    val lifecycleOwner = LocalLifecycleOwner.current
    val activity = LocalActivity.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            val girando = activity?.isChangingConfigurations == true
            if (event == Lifecycle.Event.ON_STOP && !girando) viewModel.pausar()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Al salir, ocultamos el video antes de navegar para que no quede flotando
    var saliendo by remember { mutableStateOf(false) }
    var pantallaCompleta by rememberSaveable { mutableStateOf(false) }
    val salir: () -> Unit = salir@{
        if (saliendo) return@salir // doble toque en "Volver": solo sale una vez
        saliendo = true
        viewModel.pausar()
        onVolver()
    }
    BackHandler {
        if (pantallaCompleta) pantallaCompleta = false else salir()
    }
    OcultarBarrasDelSistema(pantallaCompleta)

    val prueba = viewModel.videoPrueba
    val mensajeError = viewModel.error
    val titulo = prueba?.titulo ?: if (mensajeError != null) "Video" else "Cargando video…"

    if (pantallaCompleta && mensajeError == null && !saliendo) {
        // Pantalla completa dentro de la app: solo el video y un botón grande para salir
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            VistaReproductor(viewModel, onPantallaCompleta = { pantallaCompleta = false }, Modifier.fillMaxSize())
            BotonSecundario(
                texto = "Salir de pantalla completa",
                icono = Icons.Filled.FullscreenExit,
                colorContenido = Color.White,
                onClick = { pantallaCompleta = false },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoConVolver(titulo = titulo, onVolver = salir)

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when {
                mensajeError != null -> PanelError(
                    mensaje = mensajeError,
                    puedeReintentar = viewModel.puedeReintentar,
                    onReintentar = { viewModel.reintentar() },
                    onActualizarEnlace = if (prueba != null && onActualizarEnlace != null) {
                        { onActualizarEnlace(prueba.id) }
                    } else null
                )

                else -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .background(Color.Black, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!saliendo) {
                            VistaReproductor(viewModel, onPantallaCompleta = { pantallaCompleta = true }, Modifier.fillMaxSize())
                        }
                        if (viewModel.cargando) CircularProgressIndicator(color = Color.White)
                    }

                    // Controles grandes y accesibles
                    BotonPrincipal(
                        texto = if (viewModel.reproduciendo) "Pausar" else "Reproducir",
                        icono = if (viewModel.reproduciendo) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        onClick = { viewModel.alternarReproduccion() }
                    )
                    BotonSecundario(
                        texto = "Pantalla completa",
                        icono = Icons.Filled.Fullscreen,
                        onClick = { pantallaCompleta = true }
                    )
                }
            }

            // Información del video
            if (prueba != null) {
                // Guardar en el perfil: solo para clientes (el administrador gestiona el catálogo)
                if (onActualizarEnlace == null) {
                    BotonGuardarGrande(
                        guardado = viewModel.guardado,
                        onClick = { viewModel.alternarGuardado() }
                    )
                }
                Text(prueba.categoria, color = ColoresMarca.Cafe, style = MaterialTheme.typography.titleMedium)
                if (prueba.descripcion.isNotBlank()) {
                    Text(prueba.descripcion, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

/** PlayerView de Media3 con su barra de avance y botón de pantalla completa (sin anterior/siguiente). */
@OptIn(UnstableApi::class)
@Composable
private fun VistaReproductor(
    viewModel: ReproductorViewModel,
    onPantallaCompleta: () -> Unit,
    modifier: Modifier = Modifier
) {
    AndroidView(
        factory = { context ->
            PlayerView(context).apply {
                player = viewModel.player
                setShowNextButton(false)
                setShowPreviousButton(false)
                setShowSubtitleButton(false)
                controllerShowTimeoutMs = 4000
            }
        },
        update = { vista ->
            vista.setFullscreenButtonClickListener { onPantallaCompleta() }
        },
        modifier = modifier,
        onRelease = { vista -> vista.player = null }
    )
}

/** Mensaje de error claro con las acciones "Reintentar" y "Actualizar enlace". */
@Composable
private fun PanelError(
    mensaje: String,
    puedeReintentar: Boolean,
    onReintentar: () -> Unit,
    onActualizarEnlace: (() -> Unit)?
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                Icons.Filled.WifiOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp)
            )
            Text(
                text = mensaje,
                color = ColoresMarca.TextoPrincipal,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            if (puedeReintentar) {
                BotonPrincipal(texto = "Reintentar", icono = Icons.Filled.Refresh, onClick = onReintentar)
            }
            if (onActualizarEnlace != null) {
                BotonSecundario(texto = "Reemplazar el video", icono = Icons.Filled.Link, onClick = onActualizarEnlace)
            }
        }
    }
}

/** Oculta las barras del sistema mientras el video está en pantalla completa. */
@Composable
private fun OcultarBarrasDelSistema(ocultar: Boolean) {
    val vista = LocalView.current
    val activity = LocalActivity.current
    DisposableEffect(ocultar) {
        val ventana = activity?.window
        val controlador = ventana?.let { WindowCompat.getInsetsController(it, vista) }
        if (ocultar) {
            controlador?.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controlador?.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { controlador?.show(WindowInsetsCompat.Type.systemBars()) }
    }
}
