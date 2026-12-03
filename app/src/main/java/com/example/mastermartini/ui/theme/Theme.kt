package com.example.mastermartini.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Colores de Master Martini en el esquema de Material 3
private val ColoresMasterMartini = lightColorScheme(
    primary = VerdeMarca,             // verde: botones principales
    onPrimary = Color.White,
    primaryContainer = VerdeProfundo,
    onPrimaryContainer = Color.White,
    secondary = DoradoMarca,          // dorado: acentos
    onSecondary = Color.Black,
    background = CremaFondo,          // crema
    onBackground = TextoOscuro,
    surface = CremaTarjeta,           // tarjetas y campos
    onSurface = TextoOscuro,
    surfaceContainerHigh = CremaTarjeta,
    error = RojoError,
    onError = Color.White
)

// Sin colores dinámicos (Android 12+ cambiaba los colores de la marca)
// y siempre claro (en modo oscuro había textos invisibles)
@Composable
fun MasterMartiniTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ColoresMasterMartini,
        typography = Typography,
        content = content
    )
}
