package com.example.mastermartini.ui.components

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Publish
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Secciones de la barra inferior del cliente. */
enum class SeccionCliente(val etiqueta: String, val icono: ImageVector) {
    Inicio("Inicio", Icons.Filled.Home),
    Perfil("Perfil", Icons.Filled.Person)
}

/** Secciones de la barra inferior del administrador. */
enum class SeccionAdmin(val etiqueta: String, val icono: ImageVector) {
    Panel("Panel", Icons.Filled.Dashboard),
    Catalogo("Catálogo", Icons.Filled.VideoLibrary),
    Publicar("Publicar", Icons.Filled.Publish),
    Perfil("Perfil", Icons.Filled.Person)
}

/** Barra inferior del cliente: Inicio y Perfil (Videos ya está en el menú). */
@Composable
fun BarraCliente(actual: SeccionCliente, onSeleccion: (SeccionCliente) -> Unit) {
    BarraInferior(SeccionCliente.entries, actual, { it.etiqueta }, { it.icono }, onSeleccion)
}

/** Barra inferior del administrador: todas sus secciones en un solo lugar. */
@Composable
fun BarraAdmin(actual: SeccionAdmin?, onSeleccion: (SeccionAdmin) -> Unit) {
    BarraInferior(SeccionAdmin.entries, actual, { it.etiqueta }, { it.icono }, onSeleccion)
}

@Composable
private fun <T> BarraInferior(
    secciones: List<T>,
    actual: T?,
    etiqueta: (T) -> String,
    icono: (T) -> ImageVector,
    onSeleccion: (T) -> Unit
) {
    val colores = NavigationBarItemDefaults.colors(
        selectedIconColor = ColoresMarca.Verde,
        selectedTextColor = ColoresMarca.Verde,
        unselectedIconColor = ColoresMarca.TextoSecundario,
        unselectedTextColor = ColoresMarca.TextoSecundario,
        indicatorColor = ColoresMarca.Dorado.copy(alpha = 0.3f)
    )
    NavigationBar(
        containerColor = Color.White,
        // Sin margen extra: ya lo pone MainActivity
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        secciones.forEach { seccion ->
            val seleccionada = seccion == actual
            NavigationBarItem(
                selected = seleccionada,
                onClick = { if (!seleccionada) onSeleccion(seccion) },
                icon = { Icon(icono(seccion), contentDescription = null) },
                label = {
                    Text(
                        etiqueta(seccion),
                        fontSize = 15.sp,
                        fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Medium
                    )
                },
                colors = colores
            )
        }
    }
}
