package com.example.mastermartini.ui.screens

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import com.example.mastermartini.viewmodel.AuthViewModel
import android.util.Patterns
import androidx.compose.material.icons.filled.Email
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Store
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mastermartini.data.UsuarioSesion
import com.example.mastermartini.model.Video
import com.example.mastermartini.ui.components.CampoFormulario
import com.example.mastermartini.ui.components.ColoresMarca
import com.example.mastermartini.ui.components.EncabezadoVerde
import com.example.mastermartini.ui.components.Poppins
import com.example.mastermartini.ui.components.SelectorFormulario
import com.example.mastermartini.ui.components.TarjetaGuardada
import com.example.mastermartini.viewmodel.PerfilViewModel

/** Perfil del usuario. Sin sesión muestra los botones para entrar o registrarse. */
@Composable
fun PerfilScreen(
    onVideoClick: (Int) -> Unit,
    onIrAVideos: () -> Unit,
    onVolverMenu: () -> Unit,
    onIniciarSesion: () -> Unit,
    onRegistrarse: () -> Unit,
    viewModel: PerfilViewModel = viewModel()
) {
    val usuario = viewModel.usuario
    val context = LocalContext.current
    val fotoUriString by viewModel.fotoPerfilUri.collectAsState()
    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }
    var mostrarDialogoEditar by remember { mutableStateOf(false) }

    // Convierte el Uri elegido en una imagen mostrable en Compose
    val bitmapPerfil: ImageBitmap? = remember(fotoUriString) {
        fotoUriString?.let { uriStr ->
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriStr))?.use { stream ->
                    BitmapFactory.decodeStream(stream)?.asImageBitmap()
                }
            }.getOrNull()
        }
    }

    // Selector de fotos nativo de Android (sin permisos extra)
    val selectorFotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.actualizarFotoPerfil(uri.toString())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColoresMarca.Fondo)
            .verticalScroll(rememberScrollState())
    ) {
        // Encabezado con el avatar (foto elegida, iniciales o ícono)
        EncabezadoVerde(titulo = "MI PERFIL") {
            Avatar(
                iniciales = viewModel.iniciales,
                fotoPerfil = if (usuario != null) bitmapPerfil else null
            )
        }

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (usuario != null) {
                ContenidoConSesion(
                    usuario = usuario,
                    tieneFoto = bitmapPerfil != null,
                    guardados = viewModel.videosGuardados,
                    onCambiarFoto = {
                        selectorFotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    onEditarDatos = { mostrarDialogoEditar = true },
                    onVideoClick = onVideoClick,
                    onQuitarGuardado = { id -> viewModel.quitarGuardado(id) },
                    onIrAVideos = onIrAVideos
                )
            } else {
                ContenidoSinSesion(
                    onIniciarSesion = onIniciarSesion,
                    onRegistrarse = onRegistrarse
                )
            }

            // Siempre visible
            BotonPrincipal(texto = "Volver al menú", onClick = onVolverMenu)

            // Cerrar sesión (solo si hay sesión)
            if (usuario != null) {
                TextButton(
                    onClick = { mostrarDialogoCerrarSesion = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = null,
                        tint = ColoresMarca.Verde
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerrar sesión",
                        color = ColoresMarca.Verde,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        textDecoration = TextDecoration.Underline
                    )
                }
            }
        }
    }

    // Diálogo para editar nombre, teléfono y tipo de negocio
    if (mostrarDialogoEditar && usuario != null) {
        DialogoEditarPerfil(
            usuario = usuario,
            onDismiss = { mostrarDialogoEditar = false },
            onGuardar = { nombre, correo, telefono, tipoNegocio ->
                viewModel.actualizarDatosPerfil(nombre, correo, telefono, tipoNegocio)
                mostrarDialogoEditar = false
            }
        )
    }

    // Diálogo de confirmación para evitar cierres de sesión accidentales
    if (mostrarDialogoCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCerrarSesion = false },
            containerColor = Color.White,
            title = {
                Text(
                    text = "¿Cerrar sesión?",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.sp,
                    color = ColoresMarca.TextoPrincipal
                )
            },
            text = {
                Text(
                    text = "¿Seguro que quieres salir de tu cuenta? Podrás volver a iniciar sesión cuando quieras.",
                    fontSize = 17.sp,
                    color = ColoresMarca.TextoPrincipal,
                    lineHeight = 24.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoCerrarSesion = false
                        viewModel.cerrarSesion()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColoresMarca.Verde,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Sí, cerrar sesión",
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCerrarSesion = false }) {
                    Text(
                        text = "Cancelar",
                        color = ColoresMarca.Verde,
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        )
    }
}

@Composable
private fun DialogoEditarPerfil(
    usuario: UsuarioSesion,
    onDismiss: () -> Unit,
    onGuardar: (String, String, String, String) -> Unit
) {
    val opcionesNegocio = remember { AuthViewModel().opcionesNegocio }

    val telefonoInicial = remember(usuario) {
        usuario.telefono.removePrefix("+56").filter { it.isDigit() }.take(9)
    }

    var nombre by remember(usuario) { mutableStateOf(usuario.nombre) }
    var correo by remember(usuario) { mutableStateOf(usuario.correo) }
    var telefono by remember(usuario) { mutableStateOf(telefonoInicial) }
    var tipoNegocio by remember(usuario) { mutableStateOf(usuario.tipoNegocio) }

    var errorNombre by remember { mutableStateOf<String?>(null) }
    var errorCorreo by remember { mutableStateOf<String?>(null) }
    var errorTelefono by remember { mutableStateOf<String?>(null) }
    var errorTipoNegocio by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        title = {
            Text(
                text = "Editar mis datos",
                fontFamily = Poppins,
                fontWeight = FontWeight.Bold,
                fontSize = 21.sp,
                color = ColoresMarca.TextoPrincipal
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CampoFormulario(
                    valor = nombre,
                    onValorChange = { nuevo ->
                        nombre = nuevo.filter { it.isLetter() || it.isWhitespace() }
                        errorNombre = null
                    },
                    etiqueta = "Nombre completo",
                    icono = Icons.Filled.Person,
                    error = errorNombre,
                    placeholder = "Ej: María González",
                    mayusculas = KeyboardCapitalization.Words
                )

                CampoFormulario(
                    valor = correo,
                    onValorChange = { nuevo ->
                        // Evita espacios en el correo
                        correo = nuevo.filter { !it.isWhitespace() }
                        errorCorreo = null
                    },
                    etiqueta = "Correo electrónico",
                    icono = Icons.Filled.Email,
                    error = errorCorreo,
                    placeholder = "nombre@gmail.com",
                    tipoTeclado = KeyboardType.Email
                )

                CampoFormulario(
                    valor = telefono,
                    onValorChange = { nuevo ->
                        telefono = nuevo.filter { it.isDigit() }.take(9)
                        errorTelefono = null
                    },
                    etiqueta = "Teléfono",
                    icono = Icons.Filled.Phone,
                    error = errorTelefono,
                    placeholder = "912345678",
                    prefijo = "+56 ",
                    tipoTeclado = KeyboardType.Phone
                )

                SelectorFormulario(
                    valor = tipoNegocio,
                    opciones = opcionesNegocio,
                    onSeleccionar = { seleccion ->
                        tipoNegocio = seleccion
                        errorTipoNegocio = null
                    },
                    etiqueta = "Tipo de negocio",
                    icono = Icons.Filled.Store,
                    error = errorTipoNegocio
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val nombreLimpio = nombre.trim()
                    val correoLimpio = correo.trim()

                    errorNombre = when {
                        nombreLimpio.isBlank() -> "Ingresa tu nombre."
                        nombreLimpio.length < 3 -> "El nombre debe tener al menos 3 letras."
                        else -> null
                    }
                    errorCorreo = when {
                        correoLimpio.isBlank() -> "Ingresa tu correo electrónico."
                        !Patterns.EMAIL_ADDRESS.matcher(correoLimpio).matches() -> "Ingresa un correo válido."
                        else -> null
                    }
                    errorTelefono = if (telefono.length != 9) {
                        "Ingresa los 9 dígitos de tu teléfono."
                    } else null
                    errorTipoNegocio = if (tipoNegocio.isBlank()) {
                        "Selecciona un tipo de negocio."
                    } else null

                    if (errorNombre == null && errorCorreo == null && errorTelefono == null && errorTipoNegocio == null) {
                        onGuardar(nombreLimpio, correoLimpio, "+56 $telefono", tipoNegocio)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ColoresMarca.Verde,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Guardar cambios",
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancelar",
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    )
}

/** Círculo con foto elegida, iniciales o ícono de persona si no hay sesión. */
@Composable
private fun Avatar(
    iniciales: String,
    fotoPerfil: ImageBitmap?
) {
    Box(
        modifier = Modifier
            .size(104.dp)
            .border(3.dp, ColoresMarca.Dorado, CircleShape)
            .padding(4.dp)
            .clip(CircleShape)
            .background(Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        when {
            fotoPerfil != null -> {
                Image(
                    bitmap = fotoPerfil,
                    contentDescription = "Foto de perfil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }
            iniciales.isNotBlank() -> {
                Text(
                    text = iniciales,
                    color = ColoresMarca.Verde,
                    fontFamily = Poppins,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp
                )
            }
            else -> {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    tint = ColoresMarca.Verde,
                    modifier = Modifier.size(52.dp)
                )
            }
        }
    }
}

/** Perfil con sesión iniciada. */
@Composable
private fun ColumnScope.ContenidoConSesion(
    usuario: UsuarioSesion,
    tieneFoto: Boolean,
    guardados: List<Video>,
    onCambiarFoto: () -> Unit,
    onEditarDatos: () -> Unit,
    onVideoClick: (Int) -> Unit,
    onQuitarGuardado: (Int) -> Unit,
    onIrAVideos: () -> Unit
) {
    // Nombre
    Text(
        text = usuario.nombre,
        color = ColoresMarca.TextoPrincipal,
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth()
    )

    // Botón grande y claro para elegir o cambiar la foto de perfil
    OutlinedButton(
        onClick = onCambiarFoto,
        border = BorderStroke(2.dp, ColoresMarca.Verde),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.PhotoCamera,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (tieneFoto) "Cambiar foto de perfil" else "Elegir foto de perfil",
            fontFamily = Poppins,
            fontWeight = FontWeight.Medium,
            fontSize = 17.sp
        )
    }

    // Datos de contacto + botón para editar
    TarjetaBlanca {
        DatoPerfil("Correo", usuario.correo)
        DatoPerfil("Teléfono", usuario.telefono)
        DatoPerfil("Tipo de negocio", usuario.tipoNegocio)
        OutlinedButton(
            onClick = onEditarDatos,
            border = BorderStroke(2.dp, ColoresMarca.Verde),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Edit,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Editar mis datos",
                fontFamily = Poppins,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp
            )
        }
    }

    // Mis videos guardados
    Text(
        text = "Mis videos guardados (${guardados.size})",
        color = ColoresMarca.TextoPrincipal,
        fontFamily = Poppins,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp
    )

    if (guardados.isEmpty()) {
        TarjetaBlanca(centrado = true) {
            Text(
                text = "Aún no tienes videos guardados.\nToca el marcador de un video para guardarlo aquí.",
                color = ColoresMarca.TextoPrincipal,
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
            BotonSecundario(texto = "Explorar videos", onClick = onIrAVideos)
        }
    } else {
        LazyRow(
            contentPadding = PaddingValues(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(guardados, key = { it.id }) { video ->
                TarjetaGuardada(
                    video = video,
                    onClick = { onVideoClick(video.id) },
                    onQuitar = { onQuitarGuardado(video.id) }
                )
            }
        }
        Text(
            text = "Toca el marcador para quitar un video de tus guardados.",
            color = ColoresMarca.TextoSecundario,
            fontSize = 14.sp
        )
    }
}

/** Perfil sin sesión: invita a entrar o registrarse. */
@Composable
private fun ContenidoSinSesion(
    onIniciarSesion: () -> Unit,
    onRegistrarse: () -> Unit
) {
    TarjetaBlanca(centrado = true) {
        Text(
            text = "No has iniciado sesión",
            color = ColoresMarca.TextoPrincipal,
            fontFamily = Poppins,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Inicia sesión o crea una cuenta para ver tus datos y guardar tus videos favoritos.",
            color = ColoresMarca.TextoPrincipal,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        BotonPrincipal(texto = "Iniciar sesión", onClick = onIniciarSesion)
        BotonSecundario(texto = "Crear cuenta", onClick = onRegistrarse)
    }
}

// Componentes de esta pantalla

@Composable
private fun TarjetaBlanca(
    centrado: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = ColoresMarca.TextoPrincipal
        ),
        border = BorderStroke(1.dp, ColoresMarca.Borde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = if (centrado) Alignment.CenterHorizontally else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = contenido
        )
    }
}

@Composable
private fun BotonPrincipal(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = ColoresMarca.Verde,
            contentColor = Color.White
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Text(texto, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 17.sp)
    }
}

@Composable
private fun BotonSecundario(texto: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(2.dp, ColoresMarca.Verde),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColoresMarca.Verde),
        modifier = Modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(texto, fontFamily = Poppins, fontWeight = FontWeight.Medium, fontSize = 16.sp)
    }
}

/** Una línea "Etiqueta: valor" con la etiqueta en negrita. */
@Composable
private fun DatoPerfil(etiqueta: String, valor: String) {
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("$etiqueta: ")
            }
            append(valor)
        },
        color = ColoresMarca.TextoPrincipal,
        fontSize = 16.sp
    )
}