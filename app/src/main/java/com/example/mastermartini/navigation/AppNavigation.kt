package com.example.mastermartini.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.mastermartini.data.AuthRepository
import com.example.mastermartini.data.Rol
import com.example.mastermartini.ui.admin.CatalogoAdminScreen
import com.example.mastermartini.ui.admin.ConfirmacionVideoScreen
import com.example.mastermartini.ui.admin.PanelAdminScreen
import com.example.mastermartini.ui.admin.PerfilAdminScreen
import com.example.mastermartini.ui.admin.PublicarVideoScreen
import com.example.mastermartini.ui.components.BarraAdmin
import com.example.mastermartini.ui.components.SeccionAdmin
import com.example.mastermartini.ui.screens.LoginScreen
import com.example.mastermartini.ui.screens.MenuScreen
import com.example.mastermartini.ui.screens.CursosScreen
import com.example.mastermartini.ui.screens.DetalleCursoScreen
import com.example.mastermartini.ui.screens.DetalleEventoScreen
import com.example.mastermartini.ui.screens.DetalleRecetaScreen
import com.example.mastermartini.ui.screens.EventosScreen
import com.example.mastermartini.ui.screens.RecetasScreen
import com.example.mastermartini.ui.screens.ProductosScreen
import com.example.mastermartini.ui.screens.DetalleProductoScreen
import com.example.mastermartini.viewmodel.ProductosViewModel
import com.example.mastermartini.ui.screens.PerfilScreen
import com.example.mastermartini.ui.screens.RecuperarPasswordScreen
import com.example.mastermartini.ui.screens.RegistroScreen
import com.example.mastermartini.ui.screens.ReproductorScreen
import com.example.mastermartini.ui.screens.VideosScreen
import com.example.mastermartini.viewmodel.AuthViewModel

/** Rutas de la app en un solo lugar. */
object Rutas {
    // Comunes
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR_CLAVE = "recuperar_clave"

    // Cliente
    const val MENU = "menu"
    const val PERFIL = "perfil"
    const val VIDEOS = "videos"
    const val REPRODUCTOR_PRUEBA = "reproductor_prueba/{videoId}"
    fun reproductorPrueba(videoId: Long) = "reproductor_prueba/$videoId"
    const val RECETAS = "recetas"
    const val DETALLE_RECETA = "detalle_receta/{recetaId}"
    const val CURSOS = "cursos"
    const val DETALLE_CURSO = "detalle_curso/{cursoId}"
    const val EVENTOS = "eventos"
    const val DETALLE_EVENTO = "detalle_evento/{eventoId}"
    fun detalleReceta(recetaId: String) = "detalle_receta/$recetaId"
    fun detalleCurso(cursoId: String) = "detalle_curso/$cursoId"
    fun detalleEvento(eventoId: String) = "detalle_evento/$eventoId"
    const val PRODUCTOS = "productos"
    const val DETALLE_PRODUCTO = "detalle_producto/{codigo}"
    fun detalleProducto(codigo: String) = "detalle_producto/$codigo"

    // Administrador (cada sección de la barra inferior tiene su ruta)
    const val ADMIN_PANEL = "admin/panel"
    const val ADMIN_CATALOGO = "admin/catalogo"
    const val ADMIN_PUBLICAR = "admin/publicar"
    const val ADMIN_PERFIL = "admin/perfil"
    const val ADMIN_EDITAR = "admin/editar/{videoId}"
    const val ADMIN_CONFIRMACION = "admin/confirmacion/{videoId}"
    const val ADMIN_REPRODUCTOR_PRUEBA = "admin/reproductor_prueba/{videoId}"
    fun adminEditar(videoId: Long) = "admin/editar/$videoId"
    fun adminConfirmacion(videoId: Long) = "admin/confirmacion/$videoId"
    fun adminReproductorPrueba(videoId: Long) = "admin/reproductor_prueba/$videoId"

    fun de(seccion: SeccionAdmin) = when (seccion) {
        SeccionAdmin.Panel -> ADMIN_PANEL
        SeccionAdmin.Catalogo -> ADMIN_CATALOGO
        SeccionAdmin.Publicar -> ADMIN_PUBLICAR
        SeccionAdmin.Perfil -> ADMIN_PERFIL
    }
}

/**
 * Navegación de la app. Después del login se separa según el rol:
 * - Cliente: menú (Recetas, Videos, Cursos, Eventos) y su perfil.
 * - Administrador (rol del backend): panel, catálogo, publicar y perfil en una barra inferior.
 * Las pantallas no usan el navController, solo reciben lambdas.
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    val irASeccionAdmin: (SeccionAdmin) -> Unit = { seccion ->
        navController.navigate(Rutas.de(seccion)) {
            popUpTo(Rutas.ADMIN_PANEL) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        // Con sesión guardada se abre directo en su inicio; si no, en el login
        startDestination = when (AuthRepository().obtenerUsuarioActual()?.rol) {
            Rol.ADMINISTRADOR -> Rutas.ADMIN_PANEL
            Rol.CLIENTE -> Rutas.MENU
            null -> Rutas.LOGIN
        },
        // Transiciones suaves: al avanzar la pantalla nueva entra desde la derecha y al volver
        // desde la izquierda. Con el reproductor no hay animación (el video quedaba flotando).
        enterTransition = {
            if (conReproductor(initialState, targetState)) EnterTransition.None
            else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(DURACION_MS)) +
                fadeIn(tween(DURACION_MS))
        },
        exitTransition = {
            if (conReproductor(initialState, targetState)) ExitTransition.None
            else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Start, tween(DURACION_MS)) { it / 4 } +
                fadeOut(tween(DURACION_MS))
        },
        popEnterTransition = {
            if (conReproductor(initialState, targetState)) EnterTransition.None
            else slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(DURACION_MS)) { it / 4 } +
                fadeIn(tween(DURACION_MS))
        },
        popExitTransition = {
            if (conReproductor(initialState, targetState)) ExitTransition.None
            else slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.End, tween(DURACION_MS)) +
                fadeOut(tween(DURACION_MS))
        }
    ) {

        // ---------- Acceso ----------
        composable(Rutas.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onLogin = {
                    val esAdmin = AuthRepository().obtenerUsuarioActual()?.rol == Rol.ADMINISTRADOR
                    navController.navigate(if (esAdmin) Rutas.ADMIN_PANEL else Rutas.MENU) {
                        // Borra el historial para que "atrás" no vuelva al login
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                },
                // Cada formulario parte vacío al entrar
                onIrARegistro = {
                    authViewModel.limpiarRegistro()
                    navController.navigate(Rutas.REGISTRO) { launchSingleTop = true }
                },
                onOlvidoPassword = {
                    authViewModel.limpiarRecuperar()
                    navController.navigate(Rutas.RECUPERAR_CLAVE) { launchSingleTop = true }
                }
            )
        }

        composable(Rutas.REGISTRO) {
            RegistroScreen(
                viewModel = authViewModel,
                // Después de registrarse vuelve al login
                onRegistrado = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.REGISTRO) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Rutas.RECUPERAR_CLAVE) {
            RecuperarPasswordScreen(
                viewModel = authViewModel,
                // Vuelve al login (evita la pantalla en blanco con doble toque)
                onVolver = { navController.popBackStack(Rutas.LOGIN, inclusive = false) }
            )
        }

        // ---------- Cliente ----------
        // launchSingleTop evita abrir la misma pantalla dos veces
        composable(Rutas.MENU) {
            MenuScreen(
                onRecetas = { navController.navigate(Rutas.RECETAS) { launchSingleTop = true } },
                onVideos = { navController.navigate(Rutas.VIDEOS) { launchSingleTop = true } },
                onCursos = { navController.navigate(Rutas.CURSOS) { launchSingleTop = true } },
                onEventos = { navController.navigate(Rutas.EVENTOS) { launchSingleTop = true } },
                onProductos = { navController.navigate(Rutas.PRODUCTOS) { launchSingleTop = true } },
                onPerfil = { navController.navigate(Rutas.PERFIL) { launchSingleTop = true } }
            )
        }

        // ---------- Recetas, Cursos y Eventos (Persona 1) ----------
        composable(Rutas.RECETAS) {
            RecetasScreen(
                onRecetaClick = { id -> navController.navigate(Rutas.detalleReceta(id)) { launchSingleTop = true } },
                onVolverMenu = { navController.popBackStack(Rutas.MENU, inclusive = false) }
            )
        }
        composable(
            route = Rutas.DETALLE_RECETA,
            arguments = listOf(navArgument("recetaId") { type = NavType.StringType })
        ) { entrada ->
            DetalleRecetaScreen(
                recetaId = entrada.arguments?.getString("recetaId").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }
        composable(Rutas.CURSOS) {
            CursosScreen(
                onCursoClick = { id -> navController.navigate(Rutas.detalleCurso(id)) { launchSingleTop = true } },
                onVolverMenu = { navController.popBackStack(Rutas.MENU, inclusive = false) }
            )
        }
        composable(
            route = Rutas.DETALLE_CURSO,
            arguments = listOf(navArgument("cursoId") { type = NavType.StringType })
        ) { entrada ->
            DetalleCursoScreen(
                cursoId = entrada.arguments?.getString("cursoId").orEmpty(),
                onVolver = { navController.popBackStack() },
                onAbrirReceta = { id -> navController.navigate(Rutas.detalleReceta(id)) { launchSingleTop = true } }
            )
        }
        composable(Rutas.EVENTOS) {
            EventosScreen(
                onEventoClick = { id -> navController.navigate(Rutas.detalleEvento(id)) { launchSingleTop = true } },
                onVolverMenu = { navController.popBackStack(Rutas.MENU, inclusive = false) }
            )
        }
        composable(
            route = Rutas.DETALLE_EVENTO,
            arguments = listOf(navArgument("eventoId") { type = NavType.StringType })
        ) { entrada ->
            DetalleEventoScreen(
                eventoId = entrada.arguments?.getString("eventoId").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }

        // ---------- Información de productos (API externa Open Food Facts) ----------
        composable(Rutas.PRODUCTOS) {
            ProductosScreen(
                viewModel = viewModel(factory = ProductosViewModel.Factory),
                onProductoClick = { codigo -> navController.navigate(Rutas.detalleProducto(codigo)) { launchSingleTop = true } },
                onVolver = { navController.popBackStack(Rutas.MENU, inclusive = false) }
            )
        }
        composable(
            route = Rutas.DETALLE_PRODUCTO,
            arguments = listOf(navArgument("codigo") { type = NavType.StringType })
        ) { entrada ->
            // Comparte el ViewModel de la lista (ya tiene los productos cargados)
            val entradaLista = remember(entrada) { navController.getBackStackEntry(Rutas.PRODUCTOS) }
            DetalleProductoScreen(
                viewModel = viewModel(entradaLista, factory = ProductosViewModel.Factory),
                codigo = entrada.arguments?.getString("codigo").orEmpty(),
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.VIDEOS) {
            VideosScreen(
                onVideoCatalogoClick = { id ->
                    navController.navigate(Rutas.reproductorPrueba(id)) { launchSingleTop = true }
                },
                onVolverMenu = { navController.popBackStack(Rutas.MENU, inclusive = false) }
            )
        }

        // El cliente ve los videos del catálogo, sin la opción de reemplazarlos
        composable(
            route = Rutas.REPRODUCTOR_PRUEBA,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { entrada ->
            ReproductorScreen(
                videoPruebaId = entrada.arguments?.getLong("videoId") ?: -1L,
                onVolver = { navController.popBackStack() }
            )
        }

        composable(Rutas.PERFIL) {
            PerfilScreen(
                onVideoClick = { id -> navController.navigate(Rutas.reproductorPrueba(id)) { launchSingleTop = true } },
                onIrAVideos = { navController.navigate(Rutas.VIDEOS) { launchSingleTop = true } },
                onVolverMenu = { navController.popBackStack(Rutas.MENU, inclusive = false) },
                // Botones del perfil cuando no hay sesión
                onIniciarSesion = { navController.navigate(Rutas.LOGIN) { launchSingleTop = true } },
                onRegistrarse = {
                    authViewModel.limpiarRegistro()
                    navController.navigate(Rutas.REGISTRO) { launchSingleTop = true }
                }
            )
        }

        // ---------- Administrador (el backend exige el rol en cada llamada) ----------
        composable(Rutas.ADMIN_PANEL) {
            ConBarraAdmin(SeccionAdmin.Panel, irASeccionAdmin) {
                PanelAdminScreen(onPublicarVideo = { irASeccionAdmin(SeccionAdmin.Publicar) })
            }
        }

        composable(Rutas.ADMIN_CATALOGO) {
            ConBarraAdmin(SeccionAdmin.Catalogo, irASeccionAdmin) {
                CatalogoAdminScreen(
                    onVerVideoCatalogo = { id ->
                        navController.navigate(Rutas.adminReproductorPrueba(id)) { launchSingleTop = true }
                    },
                    onActualizarEnlace = { id ->
                        navController.navigate(Rutas.adminEditar(id)) { launchSingleTop = true }
                    },
                    onPublicar = { irASeccionAdmin(SeccionAdmin.Publicar) }
                )
            }
        }

        composable(Rutas.ADMIN_PUBLICAR) {
            ConBarraAdmin(SeccionAdmin.Publicar, irASeccionAdmin) {
                PublicarVideoScreen(
                    videoIdEditar = null,
                    onVolver = null,
                    onPublicado = { id ->
                        navController.navigate(Rutas.adminConfirmacion(id)) {
                            // El formulario queda vacío la próxima vez
                            popUpTo(Rutas.ADMIN_PUBLICAR) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable(
            route = Rutas.ADMIN_EDITAR,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { entrada ->
            ConBarraAdmin(SeccionAdmin.Catalogo, irASeccionAdmin) {
                PublicarVideoScreen(
                    videoIdEditar = entrada.arguments?.getLong("videoId"),
                    onVolver = { navController.popBackStack() },
                    onPublicado = { id ->
                        navController.navigate(Rutas.adminConfirmacion(id)) {
                            // Saca el formulario (y el reproductor con el enlace viejo) del historial
                            popUpTo(Rutas.ADMIN_CATALOGO)
                        }
                    }
                )
            }
        }

        composable(
            route = Rutas.ADMIN_CONFIRMACION,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { entrada ->
            ConBarraAdmin(null, irASeccionAdmin) {
                ConfirmacionVideoScreen(
                    videoId = entrada.arguments?.getLong("videoId") ?: -1L,
                    onVolver = { navController.popBackStack() },
                    onVerCatalogo = {
                        navController.navigate(Rutas.ADMIN_CATALOGO) {
                            popUpTo(Rutas.ADMIN_PANEL)
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        composable(
            route = Rutas.ADMIN_REPRODUCTOR_PRUEBA,
            arguments = listOf(navArgument("videoId") { type = NavType.LongType })
        ) { entrada ->
            ReproductorScreen(
                videoPruebaId = entrada.arguments?.getLong("videoId") ?: -1L,
                onVolver = { navController.popBackStack() },
                onActualizarEnlace = { id ->
                    navController.navigate(Rutas.adminEditar(id)) { launchSingleTop = true }
                }
            )
        }

        composable(Rutas.ADMIN_PERFIL) {
            ConBarraAdmin(SeccionAdmin.Perfil, irASeccionAdmin) {
                PerfilAdminScreen(
                    onSesionCerrada = {
                        navController.navigate(Rutas.LOGIN) {
                            popUpTo(navController.graph.id) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

/** Pantalla del administrador con su barra inferior fija abajo. */
@Composable
private fun ConBarraAdmin(
    seccion: SeccionAdmin?,
    onSeleccion: (SeccionAdmin) -> Unit,
    contenido: @Composable () -> Unit
) {
    Column {
        Box(Modifier.weight(1f)) { contenido() }
        BarraAdmin(seccion, onSeleccion)
    }
}

/** Duración de las transiciones: suficiente para notarlas sin hacer esperar. */
private const val DURACION_MS = 300

/** True si una de las dos pantallas es un reproductor de video (ahí no se anima). */
private fun conReproductor(desde: NavBackStackEntry, hacia: NavBackStackEntry): Boolean =
    listOf(desde, hacia).any { it.destination.route?.contains("reproductor") == true }
