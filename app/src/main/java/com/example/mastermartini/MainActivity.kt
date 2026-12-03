package com.example.mastermartini

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.CatalogoVideosRepository
import com.example.mastermartini.data.GuardadosRepository
import com.example.mastermartini.data.AsistenciaEventosRepository
import com.example.mastermartini.data.ProgresoCursosRepository
import com.example.mastermartini.data.SesionGuardada
import com.example.mastermartini.navigation.AppNavigation
import com.example.mastermartini.ui.theme.MasterMartiniTheme

/** Punto de entrada: aplica el tema y carga la navegación. */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // Conecta el caché local (Room) del catálogo de videos
        CatalogoVideosRepository.iniciar(applicationContext)
        // Recupera la sesión guardada (si el token no ha vencido) para no pedir el login otra vez
        SesionGuardada.iniciar(applicationContext)
        GuardadosRepository.iniciar(applicationContext)
        ProgresoCursosRepository.iniciar(applicationContext)
        AsistenciaEventosRepository.iniciar(applicationContext)
        if (AuthRepository.usuarioActual == null) AuthRepository.restaurarSesion()
        setContent {
            MasterMartiniTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation()
                    }
                }
            }
        }
    }
}
