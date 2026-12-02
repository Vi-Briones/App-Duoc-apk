package com.example.mastermartini.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.ControlTamanoTexto
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.viewmodel.EventosViewModel

@Composable
fun DetalleEventoScreen(
    eventoId: String,
    onVolver: () -> Unit,
    viewModel: EventosViewModel = viewModel()
) {
    val evento = viewModel.obtenerEventoPorId(eventoId)
    var escalaTexto by remember { mutableFloatStateOf(1.0f) }
    val confirmados by viewModel.eventosConfirmados.collectAsState()
    val asistenciaConfirmada = eventoId in confirmados
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        EncabezadoVerde(titulo = "DETALLE DEL EVENTO") {}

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

            if (evento == null) {
                Text(
                    text = "No se encontró el evento seleccionado.",
                    fontSize = (18 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )
            } else {
                Text(
                    text = evento.titulo,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = (24 * escalaTexto).sp,
                    lineHeight = (30 * escalaTexto).sp,
                    color = ColoresMarca.TextoPrincipal
                )

                // Ficha de fecha, horario y lugar/modalidad
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        DatoEvento(
                            icono = Icons.Filled.CalendarToday,
                            etiqueta = "Fecha",
                            valor = evento.fecha,
                            escalaTexto = escalaTexto
                        )
                        DatoEvento(
                            icono = Icons.Filled.Schedule,
                            etiqueta = "Horario",
                            valor = evento.horario,
                            escalaTexto = escalaTexto
                        )
                        DatoEvento(
                            icono = Icons.Filled.LocationOn,
                            etiqueta = "Lugar / Modalidad",
                            valor = evento.lugarOModalidad,
                            escalaTexto = escalaTexto
                        )
                    }
                }

                // Descripción
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ColoresMarca.Borde),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Descripción",
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Bold,
                            fontSize = (20 * escalaTexto).sp,
                            color = ColoresMarca.Verde
                        )
                        Text(
                            text = evento.descripcion,
                            fontSize = (17 * escalaTexto).sp,
                            color = ColoresMarca.TextoPrincipal,
                            lineHeight = (25 * escalaTexto).sp
                        )
                    }
                }

                // Acción principal: Confirmar asistencia
                Button(
                    onClick = { viewModel.alternarAsistencia(evento.id) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (asistenciaConfirmada) ColoresMarca.Dorado else ColoresMarca.Verde,
                        contentColor = if (asistenciaConfirmada) Color.Black else Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                ) {
                    Icon(
                        imageVector = if (asistenciaConfirmada) Icons.Filled.CheckCircle else Icons.Filled.EventAvailable,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (asistenciaConfirmada) "Asistencia confirmada" else "Confirmar asistencia",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                }

                if (asistenciaConfirmada) {
                    Text(
                        text = "Tu cupo quedó reservado. Toca el botón nuevamente si deseas cancelar.",
                        fontSize = (14 * escalaTexto).sp,
                        color = ColoresMarca.TextoSecundario
                    )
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
                    text = "Volver a eventos",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Medium,
                    fontSize = 17.sp
                )
            }
        }
    }
}

@Composable
private fun DatoEvento(
    icono: ImageVector,
    etiqueta: String,
    valor: String,
    escalaTexto: Float
) {
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = ColoresMarca.Verde,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(22.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = etiqueta,
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = (15 * escalaTexto).sp,
                color = ColoresMarca.Verde
            )
            Text(
                text = valor,
                fontSize = (17 * escalaTexto).sp,
                lineHeight = (23 * escalaTexto).sp,
                color = ColoresMarca.TextoPrincipal
            )
        }
    }
}