package com.example.mastermartini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.data.productos.ProductoInfo
import com.example.mastermartini.data.productos.TraductorProductos
import com.example.mastermartini.model.EstadoContenido
import com.example.mastermartini.ui.components.AvisoDestacado
import com.example.mastermartini.ui.components.BotonPrincipal
import com.example.mastermartini.ui.components.BotonSecundario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.ui.components.rememberImagenRemota
import com.example.mastermartini.viewmodel.ProductosViewModel

/** Texto que deja claro que es información de una fuente externa, no publicidad. */
private const val NOTA_FUENTE =
    "Información de Open Food Facts, una base de datos abierta y colaborativa. " +
        "Puede estar incompleta: revisa siempre la etiqueta del envase."

/** Lista informativa de productos Master Martini (API externa). */
@Composable
fun ProductosScreen(
    viewModel: ProductosViewModel,
    onProductoClick: (String) -> Unit,
    onVolver: () -> Unit
) {
    val busqueda by viewModel.busqueda.collectAsState()
    val estado by viewModel.estado.collectAsState()
    val desdeCache by viewModel.desdeCache.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Información de productos", onVolver = onVolver) {
            Text(
                "Ingredientes y alérgenos de productos Master Martini",
                color = Color.White,
                style = MaterialTheme.typography.bodyLarge
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                OutlinedTextField(
                    value = busqueda,
                    onValueChange = viewModel::actualizarBusqueda,
                    placeholder = { Text("Buscar producto o alérgeno (ej. leche)", fontSize = 16.sp) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = ColoresMarca.Verde) },
                    trailingIcon = {
                        if (busqueda.isNotBlank()) {
                            IconButton(onClick = { viewModel.actualizarBusqueda("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = ColoresMarca.Verde,
                        unfocusedBorderColor = ColoresMarca.Borde
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item { NotaFuente() }
            if (desdeCache) {
                item {
                    AvisoDestacado("Sin conexión con Open Food Facts. Mostrando la información guardada en el teléfono.")
                }
            }

            when (val actual = estado) {
                is EstadoContenido.Cargando -> item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 32.dp)
                    ) {
                        CircularProgressIndicator(color = ColoresMarca.Verde)
                        Spacer(Modifier.height(12.dp))
                        Text("Cargando productos…", fontSize = 18.sp, color = ColoresMarca.TextoPrincipal)
                    }
                }
                is EstadoContenido.Error -> item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        AvisoDestacado(actual.mensaje)
                        BotonSecundario(texto = "Reintentar", icono = Icons.Filled.Refresh, onClick = viewModel::cargar)
                    }
                }
                is EstadoContenido.Vacio -> item {
                    AvisoDestacado("No encontramos productos con \"$busqueda\".")
                }
                is EstadoContenido.Exito -> items(actual.datos, key = { it.codigo }) { producto ->
                    TarjetaProducto(producto, onClick = { onProductoClick(producto.codigo) })
                }
            }
        }
    }
}

@Composable
private fun NotaFuente() {
    Row(verticalAlignment = Alignment.Top) {
        Icon(Icons.Filled.Info, contentDescription = null, tint = ColoresMarca.Verde, modifier = Modifier.size(22.dp))
        Text(
            NOTA_FUENTE,
            fontSize = 15.sp,
            lineHeight = 21.sp,
            color = ColoresMarca.TextoSecundario,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}

@Composable
private fun TarjetaProducto(producto: ProductoInfo, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            FotoProducto(producto.imagenChicaUrl, Modifier.size(96.dp))
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    producto.nombre,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    lineHeight = 24.sp,
                    color = ColoresMarca.TextoPrincipal
                )
                producto.linea?.let { Text("Línea: $it", fontSize = 16.sp, color = ColoresMarca.Cafe) }
                Text(
                    if (producto.alergenos.isEmpty()) "Alérgenos: sin datos"
                    else "Contiene: ${producto.alergenos.joinToString(", ")}",
                    fontSize = 16.sp,
                    fontWeight = if (producto.alergenos.isEmpty()) FontWeight.Normal else FontWeight.Bold,
                    color = if (producto.alergenos.isEmpty()) ColoresMarca.TextoSecundario else ColoresMarca.RojoItalia
                )
            }
        }
    }
}

/** Foto del envase desde Open Food Facts; si no hay, un recuadro verde. */
@Composable
private fun FotoProducto(url: String?, modifier: Modifier = Modifier) {
    val forma = RoundedCornerShape(12.dp)
    val imagen = url?.let { rememberImagenRemota(it) }
    if (imagen != null) {
        Image(
            imagen,
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = modifier
                .clip(forma)
                .background(Color.White)
        )
    } else {
        Box(
            modifier = modifier
                .clip(forma)
                .background(ColoresMarca.Verde.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Text("Sin foto", color = ColoresMarca.Verde, fontSize = 14.sp, textAlign = TextAlign.Center)
        }
    }
}

/** Ficha completa de un producto: foto, alérgenos, Nutri-Score e ingredientes. */
@Composable
fun DetalleProductoScreen(
    viewModel: ProductosViewModel,
    codigo: String,
    onVolver: () -> Unit
) {
    val producto = viewModel.obtenerPorCodigo(codigo)
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoConVolver(titulo = producto?.nombre ?: "Producto", textoVolver = "Volver a productos", onVolver = onVolver)

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (producto == null) {
                AvisoDestacado("No encontramos este producto.")
                BotonPrincipal(texto = "Volver a productos", onClick = onVolver)
                return@Column
            }

            FotoProducto(
                producto.imagenUrl ?: producto.imagenChicaUrl,
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            Text(
                "Nombre del envase (puede estar en el idioma de origen).",
                fontSize = 14.sp,
                color = ColoresMarca.TextoSecundario
            )
            producto.linea?.let { Dato("Línea", it) }
            producto.cantidad?.let { Dato("Contenido", it) }

            Seccion("Alérgenos") {
                if (producto.alergenos.isEmpty()) {
                    Text("Sin datos de alérgenos. Revisa la etiqueta del envase.", fontSize = 17.sp, color = ColoresMarca.TextoSecundario)
                } else {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        producto.alergenos.forEach { Etiqueta("Contiene $it", ColoresMarca.RojoItalia) }
                    }
                }
                if (producto.trazas.isNotEmpty()) {
                    Text(
                        "Puede contener trazas de: ${producto.trazas.joinToString(", ")}.",
                        fontSize = 16.sp,
                        color = ColoresMarca.TextoPrincipal
                    )
                }
            }

            Seccion("Nutri-Score") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(colorNutriscore(producto.nutriscore)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(producto.nutriscore ?: "?", color = Color.White, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 26.sp)
                    }
                    Text(
                        TraductorProductos.explicarNutriscore(producto.nutriscore),
                        fontSize = 17.sp,
                        lineHeight = 23.sp,
                        color = ColoresMarca.TextoPrincipal,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            Seccion("Ingredientes") {
                Text(
                    producto.ingredientes ?: "Sin lista de ingredientes en Open Food Facts.",
                    fontSize = 17.sp,
                    lineHeight = 24.sp,
                    color = ColoresMarca.TextoPrincipal
                )
            }

            Dato("Código de barras", producto.codigo)
            NotaFuente()
            BotonSecundario(texto = "Volver a productos", onClick = onVolver)
        }
    }
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(titulo, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 20.sp, color = ColoresMarca.Verde)
            contenido()
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Text(
        "$etiqueta: $valor",
        fontSize = 17.sp,
        color = ColoresMarca.TextoPrincipal,
        modifier = Modifier.heightIn(min = 24.dp)
    )
}

@Composable
private fun Etiqueta(texto: String, color: Color) {
    Text(
        texto,
        color = Color.White,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(color)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    )
}

/** Colores oficiales aproximados del Nutri-Score. */
private fun colorNutriscore(letra: String?): Color = when (letra) {
    "A" -> Color(0xFF038141)
    "B" -> Color(0xFF85BB2F)
    "C" -> Color(0xFFE6A100)
    "D" -> Color(0xFFEE8100)
    "E" -> Color(0xFFE63E11)
    else -> Color(0xFF8A8A8A)
}
