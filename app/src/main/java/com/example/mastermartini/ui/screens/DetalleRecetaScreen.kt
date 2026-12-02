package com.example.mastermartini.ui.screens

import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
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
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.ControlTamanoTexto
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.viewmodel.RecetasViewModel
import java.util.Locale

@Composable
fun DetalleRecetaScreen(
    recetaId: String,
    onVolver: () -> Unit,
    viewModel: RecetasViewModel = viewModel()
) {
    val receta = viewModel.obtenerRecetaPorId(recetaId)
    var escalaTexto by remember { mutableFloatStateOf(1.0f) }

    // Estado del checklist de ingredientes (índice -> marcado)
    val ingredientesMarcados = remember(recetaId) { mutableStateMapOf<Int, Boolean>() }

    val context = LocalContext.current
    var tts by remember { mutableStateOf<TextToSpeech?>(null) }
    var ttsListo by remember { mutableStateOf(false) }
    var estaLeyendo by remember { mutableStateOf(false) }

    // Inicializa el lector de voz nativo y lo detiene al salir de la pantalla
    DisposableEffect(context) {
        var instanciaTts: TextToSpeech? = null
        instanciaTts = TextToSpeech(context) { estado ->
            if (estado == TextToSpeech.SUCCESS) {
                val resultadoIdioma = instanciaTts?.setLanguage(Locale("es", "CL"))
                if (resultadoIdioma == TextToSpeech.LANG_MISSING_DATA ||
                    resultadoIdioma == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    instanciaTts?.setLanguage(Locale("es", "ES"))
                }
                instanciaTts?.setSpeechRate(0.95f)
                instanciaTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        estaLeyendo = true
                    }

                    override fun onDone(utteranceId: String?) {
                        estaLeyendo = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        estaLeyendo = false
                    }
                })
                ttsListo = true
            }
        }
        tts = instanciaTts

        onDispose {
            instanciaTts.stop()
            instanciaTts.shutdown()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoVerde(titulo = "FICHA DE RECETA") {}

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Selector A- / A+ para lectura cómoda
            ControlTamanoTexto(
                escala = escalaTexto,
                onDisminuir = { escalaTexto = (escalaTexto - 0.2f).coerceAtLeast(1.0f) },
                onAumentar = { escalaTexto = (escalaTexto + 0.2f).coerceAtMost(1.4f) }
            )

            if (receta == null) {
                Text(
                    text = "No se encontró la receta seleccionada.",
                    fontSize = (18 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )
            } else {
                // Botón grande para escuchar o detener la receta en voz alta
                Button(
                    onClick = {
                        if (estaLeyendo) {
                            tts?.stop()
                            estaLeyendo = false
                        } else {
                            val textoALeer = buildString {
                                append("Receta: ${receta.titulo}. ")
                                append("Ingredientes: ")
                                receta.ingredientes.forEach { append("$it. ") }
                                append("Pasos de preparación: ")
                                receta.pasos.forEachIndexed { index, paso ->
                                    append("Paso ${index + 1}: $paso. ")
                                }
                            }
                            tts?.speak(textoALeer, TextToSpeech.QUEUE_FLUSH, null, "receta_${receta.id}")
                        }
                    },
                    enabled = ttsListo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (estaLeyendo) ColoresMarca.Cafe else ColoresMarca.Dorado,
                        contentColor = if (estaLeyendo) Color.White else Color.Black
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(
                        imageVector = if (estaLeyendo) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (estaLeyendo) "Detener lectura" else "Escuchar receta",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                Image(
                    painter = painterResource(id = receta.imagenRes),
                    contentDescription = receta.titulo,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(16.dp))
                )

                Text(
                    text = receta.titulo,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (24 * escalaTexto).sp,
                    lineHeight = (30 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                Text(
                    text = "${receta.categoria} · ${receta.tiempoPreparacion} · Dificultad: ${receta.dificultad}",
                    fontSize = (16 * escalaTexto).sp,
                    color = ColoresMarca.TextoSecundario
                )

                // Ingredientes con checklist interactivo
                val totalMarcados = ingredientesMarcados.values.count { it }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ingredientes ($totalMarcados/${receta.ingredientes.size})",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = (20 * escalaTexto).sp,
                            color = ColoresMarca.Verde
                        )
                        Text(
                            text = "Toca cada ingrediente para marcarlo como listo.",
                            fontSize = (14 * escalaTexto).sp,
                            color = ColoresMarca.TextoSecundario
                        )
                        receta.ingredientes.forEachIndexed { index, ingrediente ->
                            val marcado = ingredientesMarcados[index] == true
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { ingredientesMarcados[index] = !marcado }
                                    .padding(vertical = 4.dp)
                            ) {
                                Checkbox(
                                    checked = marcado,
                                    onCheckedChange = { ingredientesMarcados[index] = it },
                                    colors = CheckboxDefaults.colors(
                                        checkedColor = ColoresMarca.Verde,
                                        uncheckedColor = ColoresMarca.Verde,
                                        checkmarkColor = Color.White
                                    )
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = ingrediente,
                                    fontSize = (17 * escalaTexto).sp,
                                    color = if (marcado) ColoresMarca.TextoSecundario else ColoresMarca.TextoPrincipal,
                                    textDecoration = if (marcado) TextDecoration.LineThrough else TextDecoration.None,
                                    lineHeight = (24 * escalaTexto).sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Pasos de preparación
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Pasos de preparación",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = (20 * escalaTexto).sp,
                            color = ColoresMarca.Verde
                        )
                        receta.pasos.forEachIndexed { index, paso ->
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text(
                                    text = "${index + 1}.",
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (17 * escalaTexto).sp,
                                    color = ColoresMarca.Verde
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = paso,
                                    fontSize = (17 * escalaTexto).sp,
                                    color = ColoresMarca.TextoPrincipal,
                                    lineHeight = (24 * escalaTexto).sp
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
                    text = "Volver a recetas",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp
                )
            }
        }
    }
}