package com.example.mastermartini.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.model.VideoCatalogo
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.BotonSecundario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.Poppins

/** Datos de ejemplo del panel (no vienen de ningún servidor). */
private val PersonasPorCurso = listOf(
    "Chocolatería básica" to 11,
    "Masas de hoja" to 8,
    "Cremas para vitrina" to 5
)

/** Panel de administración: tres indicadores grandes y una acción principal. */
@Composable
fun PanelAdminScreen(
    onPublicarVideo: () -> Unit
) {
    // Dato real del backend: el video con más vistas (las otras tarjetas son de ejemplo).
    var masVisto by remember { mutableStateOf<VideoCatalogo?>(null) }
    var cargandoMasVisto by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        masVisto = runCatching { CatalogoVideosRepository.masVisto() }.getOrNull()
        cargandoMasVisto = false
    }
    var verCursos by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Panel de administración", onVolver = null)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TarjetaIndicador(
                icono = Icons.Filled.PlayCircle,
                titulo = "Video más visto",
                valor = masVisto?.titulo ?: if (cargandoMasVisto) "Cargando…" else "Aún no hay videos publicados",
                detalle = masVisto?.let { "${it.vistas} " + if (it.vistas == 1L) "vista" else "vistas" }
            )
            TarjetaIndicador(
                icono = Icons.AutoMirrored.Filled.MenuBook,
                titulo = "Receta más vista",
                valor = "Tarta de chocolate",
                detalle = "92 vistas"
            )
            TarjetaIndicador(
                icono = Icons.Filled.Groups,
                titulo = "Personas cursando",
                valor = "${PersonasPorCurso.sumOf { it.second }} personas",
                detalle = null
            ) {
                BotonSecundario(texto = "Ver por curso", onClick = { verCursos = true })
            }
        }

        // Acción principal fija abajo
        Box(Modifier.padding(16.dp)) {
            BotonPrincipal(
                texto = "Publicar video",
                icono = Icons.Filled.Publish,
                onClick = onPublicarVideo
            )
        }
    }

    if (verCursos) {
        AlertDialog(
            onDismissRequest = { verCursos = false },
            title = { Text("Personas por curso", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PersonasPorCurso.forEachIndexed { indice, (curso, personas) ->
                        if (indice > 0) HorizontalDivider(color = ColoresMarca.Borde)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(curso, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                            Text(
                                "$personas",
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = ColoresMarca.Verde
                            )
                        }
                    }
                }
            },
            confirmButton = {
                BotonPrincipal(texto = "Cerrar", onClick = { verCursos = false })
            },
            containerColor = Color.White
        )
    }
}

/** Tarjeta grande de ancho completo con un dato destacado. */
@Composable
private fun TarjetaIndicador(
    icono: ImageVector,
    titulo: String,
    valor: String,
    detalle: String?,
    accion: @Composable () -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .background(ColoresMarca.Dorado.copy(alpha = 0.25f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icono, contentDescription = null, tint = ColoresMarca.Verde, modifier = Modifier.size(30.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(titulo, color = ColoresMarca.Cafe, style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = valor,
                color = ColoresMarca.TextoPrincipal,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                lineHeight = 30.sp
            )
            if (detalle != null) {
                Text(
                    text = detalle,
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    modifier = Modifier.heightIn(min = 24.dp)
                )
            }
            accion()
        }
    }
}
