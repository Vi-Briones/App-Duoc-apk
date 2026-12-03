package com.example.mastermartini.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.ui.components.BarraCliente
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.SeccionCliente
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.data.AuthRepository
/**
 * Menú principal: saludo personalizado y cuatro accesos grandes.
 */
@Composable
fun MenuScreen(
    onRecetas: () -> Unit,
    onVideos: () -> Unit,
    onCursos: () -> Unit,
    onEventos: () -> Unit,
    onProductos: () -> Unit,
    onPerfil: () -> Unit
) {
    val nombre = AuthRepository().obtenerUsuarioActual()?.nombre?.trim()?.substringBefore(' ')
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            EncabezadoVerde(titulo = if (nombre.isNullOrBlank()) "¡Hola!" else "¡Hola, $nombre!") {
                Text(
                    text = "¿Qué quieres aprender hoy?",
                    color = Color.White,
                    fontSize = 19.sp
                )
            }

            // Accesos grandes 2 x 2
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AccesoMenu(
                        texto = "Recetas",
                        icono = Icons.Filled.Restaurant,
                        fondo = ColoresMarca.Verde,
                        colorTexto = Color.White,
                        habilitado = true,
                        onClick = onRecetas,
                        modifier = Modifier.weight(1f)
                    )
                    AccesoMenu(
                        texto = "Videos",
                        icono = Icons.Filled.PlayCircle,
                        fondo = ColoresMarca.Dorado,
                        colorTexto = Color.Black,
                        habilitado = true,
                        onClick = onVideos,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    AccesoMenu(
                        texto = "Cursos",
                        icono = Icons.Filled.School,
                        fondo = ColoresMarca.Dorado,
                        colorTexto = Color.Black,
                        habilitado = true,
                        onClick = onCursos,
                        modifier = Modifier.weight(1f)
                    )
                    AccesoMenu(
                        texto = "Eventos",
                        icono = Icons.Filled.Event,
                        fondo = ColoresMarca.Verde,
                        colorTexto = Color.White,
                        habilitado = true,
                        onClick = onEventos,
                        modifier = Modifier.weight(1f)
                    )
                }
                // Apartado informativo (API externa Open Food Facts)
                AccesoInformativo(onClick = onProductos)
            }

            Spacer(Modifier.height(4.dp))
        }

        // Barra inferior: Inicio / Perfil (Videos ya está como acceso grande)
        BarraCliente(SeccionCliente.Inicio) { if (it == SeccionCliente.Perfil) onPerfil() }
    }
}

/** Botón grande cuadrado del menú. Si no está habilitado, muestra "Próximamente". */
@Composable
private fun AccesoMenu(
    texto: String,
    icono: ImageVector,
    fondo: Color,
    colorTexto: Color,
    habilitado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        enabled = habilitado,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = fondo,
            disabledContainerColor = fondo.copy(alpha = 0.7f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier.height(168.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icono,
                contentDescription = null, // el texto de abajo ya dice qué es
                tint = colorTexto,
                modifier = Modifier.size(56.dp)
            )
            Text(
                text = texto,
                color = colorTexto,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                textAlign = TextAlign.Center
            )
            if (!habilitado) {
                Text(
                    text = "Próximamente",
                    color = colorTexto,
                    fontSize = 16.sp
                )
            }
        }
    }
}

/** Acceso ancho a la información de productos: ingredientes y alérgenos (no es una tienda). */
@Composable
private fun AccesoInformativo(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(2.dp, ColoresMarca.Verde),
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Icon(Icons.Filled.Info, contentDescription = null, tint = ColoresMarca.Verde, modifier = Modifier.size(44.dp))
            Column(Modifier.padding(start = 14.dp)) {
                Text(
                    text = "Información de productos",
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
                Text("Ingredientes y alérgenos", color = ColoresMarca.TextoSecundario, fontSize = 16.sp)
            }
        }
    }
}
