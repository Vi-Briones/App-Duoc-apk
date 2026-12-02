package com.example.mastermartini.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Switch grande y llamativo para activar o desactivar el modo de letra grande (+50).
 * Mantiene la misma firma para no tener que modificar las pantallas de detalle.
 */
@Composable
fun ControlTamanoTexto(
    escala: Float,
    onDisminuir: () -> Unit,
    onAumentar: () -> Unit
) {
    val letraGrandeActiva = escala > 1.05f

    val alternarTamano = {
        if (letraGrandeActiva) {
            // Vuelve a tamaño normal (1.0f)
            onDisminuir()
            onDisminuir()
        } else {
            // Sube a tamaño muy grande (1.4f)
            onAumentar()
            onAumentar()
        }
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(
            width = if (letraGrandeActiva) 2.dp else 1.dp,
            color = if (letraGrandeActiva) ColoresMarca.Verde else ColoresMarca.Borde
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alternarTamano() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Letra grande",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = ColoresMarca.TextoPrincipal
                )
                Text(
                    text = if (letraGrandeActiva) "Activada para lectura cómoda" else "Toca para agrandar el texto",
                    fontSize = 14.sp,
                    color = if (letraGrandeActiva) ColoresMarca.Verde else ColoresMarca.TextoSecundario
                )
            }

            SwitchLlamativo(
                activado = letraGrandeActiva,
                onClick = alternarTamano
            )
        }
    }
}

/** Switch estilo píldora con degradado y círculo blanco deslizante. */
@Composable
private fun SwitchLlamativo(
    activado: Boolean,
    onClick: () -> Unit
) {
    val anchoSwitch = 74.dp
    val altoSwitch = 40.dp
    val tamanoCirculo = 32.dp
    val margenInterno = 4.dp

    val desplazamientoX by animateDpAsState(
        targetValue = if (activado) anchoSwitch - tamanoCirculo - margenInterno else margenInterno,
        animationSpec = tween(durationMillis = 220),
        label = "desplazamientoSwitch"
    )

    val fondoSwitch = if (activado) {
        // Degradado llamativo en tonos verde/turquesa como tu referencia
        Brush.horizontalGradient(
            colors = listOf(Color(0xFF4ADE80), ColoresMarca.Verde)
        )
    } else {
        Brush.horizontalGradient(
            colors = listOf(Color(0xFFD1D5DB), Color(0xFFB8C0CC))
        )
    }

    Box(
        modifier = Modifier
            .width(anchoSwitch)
            .height(altoSwitch)
            .clip(CircleShape)
            .background(fondoSwitch)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = desplazamientoX)
                .size(tamanoCirculo)
                .shadow(elevation = 3.dp, shape = CircleShape)
                .clip(CircleShape)
                .background(Color.White)
        )
    }
}