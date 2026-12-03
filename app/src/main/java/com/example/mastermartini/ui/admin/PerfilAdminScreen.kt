package com.example.mastermartini.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoConVolver
import com.example.mastermartini.ui.components.Poppins

/** Perfil del administrador: avatar con iniciales, insignia, datos y cerrar sesión. */
@Composable
fun PerfilAdminScreen(onSesionCerrada: () -> Unit) {
    val repositorio = remember { AuthRepository() }
    val usuario = remember { repositorio.obtenerUsuarioActual() }
    val nombre = usuario?.nombre ?: "Administrador"
    val iniciales = nombre.split(" ").filter { it.isNotBlank() }
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }.take(2).joinToString("")

    Column(
        Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
    ) {
        EncabezadoConVolver(titulo = "Mi perfil", onVolver = null)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Avatar con la insignia "ADMINISTRADOR" encima del borde inferior
            Box(contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 14.dp)
                        .size(120.dp)
                        .background(ColoresMarca.Verde, CircleShape)
                        .border(4.dp, ColoresMarca.Dorado, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(iniciales, color = Color.White, fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 42.sp)
                }
                Text(
                    "ADMINISTRADOR",
                    color = Color.White,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier
                        .offset(y = 2.dp)
                        .background(ColoresMarca.Dorado, RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 4.dp)
                )
            }
            Text(nombre, style = MaterialTheme.typography.headlineMedium, color = ColoresMarca.TextoPrincipal)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, ColoresMarca.Borde),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Dato("Correo", usuario?.correo.orEmpty())
                    Dato("Tipo de cuenta", "Administrador")
                }
            }
        }

        OutlinedButton(
            onClick = {
                repositorio.cerrarSesion()
                GuardadosRepository.limpiar()
                onSesionCerrada()
            },
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, MaterialTheme.colorScheme.error),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .heightIn(min = 60.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(Modifier.width(10.dp))
            Text("Cerrar sesión", fontFamily = Poppins, fontWeight = FontWeight.Bold, fontSize = 19.sp)
        }
    }
}

@Composable
private fun Dato(etiqueta: String, valor: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.bodyMedium, color = ColoresMarca.TextoSecundario)
        Text(valor, style = MaterialTheme.typography.titleMedium, color = ColoresMarca.TextoPrincipal)
    }
}
