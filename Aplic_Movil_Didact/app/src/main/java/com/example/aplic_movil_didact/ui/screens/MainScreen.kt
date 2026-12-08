package com.example.aplic_movil_didact.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.domain.model.Pestana
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.entrarAdelante
import com.example.aplic_movil_didact.entrarAtras
import com.example.aplic_movil_didact.navigation.Screen
import com.example.aplic_movil_didact.salirAdelante
import com.example.aplic_movil_didact.salirAtras
import com.example.aplic_movil_didact.ui.components.AutoRefresco
import com.example.aplic_movil_didact.ui.components.BannerSinConexion
import com.example.aplic_movil_didact.viewmodels.FiltroTarea
import com.example.aplic_movil_didact.viewmodels.MainViewModel
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Ícono de cada pestaña (el título viene del dominio). */
fun Pestana.icono(): ImageVector = when (this) {
    Pestana.INICIO -> Icons.Filled.Home
    Pestana.MIS_NOTAS -> Icons.Filled.Grade
    Pestana.PUPILO -> Icons.Filled.ChildCare
    Pestana.AVANCES -> Icons.Filled.Assessment
    Pestana.INFORMES -> Icons.AutoMirrored.Filled.Assignment
    Pestana.USUARIOS -> Icons.Filled.Group
    Pestana.AJUSTES -> Icons.Filled.Settings
}

/**
 * Pantalla principal después del login: barra de pestañas según el ROL,
 * navegación interna (asignatura -> tarea / revisar, perfil) y sincronización automática.
 */
@Composable
fun MainScreen(
    onSesionCerrada: () -> Unit,
    mainVm: MainViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by mainVm.uiState.collectAsStateWithLifecycle()
    val usuario = estado.usuario

    // Si no hay sesión (se cerró o Android cerró la app en segundo plano) se vuelve al login
    if (usuario == null) {
        LaunchedEffect(Unit) { onSesionCerrada() }
        return
    }

    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }

    // Android 13+: se pide el permiso de notificaciones al entrar (notas nuevas y comprobantes)
    val permisoNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    // "Tiempo real": cada 15 segundos sube lo pendiente y baja lo nuevo de los microservicios
    AutoRefresco(intervaloMs = 15_000L) { mainVm.sincronizar(manual = false) }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            mainVm.mensajeMostrado()
        }
    }

    val navController = rememberNavController()
    val pestanas = estado.pestanas
    val pagerState = rememberPagerState(pageCount = { pestanas.size })
    val scope = rememberCoroutineScope()
    val entradaActual by navController.currentBackStackEntryAsState()
    val enPestanas = entradaActual?.destination?.route.let { it == null || it == Screen.Tabs.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            NavigationBar {
                pestanas.forEachIndexed { index, pestana ->
                    NavigationBarItem(
                        icon = { Icon(pestana.icono(), contentDescription = pestana.titulo) },
                        label = { Text(pestana.titulo) },
                        selected = enPestanas && pagerState.currentPage == index,
                        onClick = {
                            if (!enPestanas) navController.popBackStack(Screen.Tabs.route, inclusive = false)
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            AnimatedVisibility(visible = estado.sinConexion, enter = expandVertically(), exit = shrinkVertically()) {
                BannerSinConexion()
            }
            NavHost(
                navController = navController,
                startDestination = Screen.Tabs.route,
                modifier = Modifier.fillMaxSize(),
                enterTransition = { entrarAdelante },
                exitTransition = { salirAdelante },
                popEnterTransition = { entrarAtras },
                popExitTransition = { salirAtras }
            ) {
                composable(Screen.Tabs.route) {
                    PestanasDeslizables(
                        pagerState = pagerState,
                        pestanas = pestanas,
                        usuario = usuario,
                        sincronizando = estado.sincronizando,
                        onRefrescar = { mainVm.sincronizar(manual = true) },
                        onAbrirAsignatura = { id, nombre -> navController.navigate(Screen.Asignatura.con(id, nombre)) },
                        onAbrirPerfil = { navController.navigate(Screen.Perfil.route) },
                        onCerrarSesion = { mainVm.cerrarSesion() },
                        ultimaSincronizacion = estado.ultimaSincronizacion,
                        usuariosEnLinea = estado.usuariosEnLinea,
                        academicoEnLinea = estado.academicoEnLinea
                    )
                }
                composable(
                    route = Screen.Asignatura.route,
                    arguments = listOf(
                        navArgument(Screen.Asignatura.ARG_ID) { type = NavType.IntType },
                        navArgument(Screen.Asignatura.ARG_NOMBRE) { type = NavType.StringType }
                    )
                ) { entrada ->
                    SubjectScreen(
                        asignaturaId = entrada.arguments?.getInt(Screen.Asignatura.ARG_ID) ?: 0,
                        asignaturaNombre = entrada.arguments?.getString(Screen.Asignatura.ARG_NOMBRE).orEmpty(),
                        onVolver = { navController.popBackStack() },
                        onIniciarTarea = { titulo, asignatura, unidad ->
                            navController.navigate(Screen.Tarea.con(titulo, asignatura, unidad))
                        },
                        onRevisarTarea = { titulo, asignatura, unidad ->
                            navController.navigate(Screen.Revisar.con(titulo, asignatura, unidad))
                        }
                    )
                }
                composable(
                    route = Screen.Tarea.route,
                    arguments = listOf(
                        navArgument(Screen.Tarea.ARG_TITULO) { type = NavType.StringType },
                        navArgument(Screen.Tarea.ARG_ASIGNATURA) { type = NavType.StringType },
                        navArgument(Screen.Tarea.ARG_UNIDAD) { type = NavType.StringType }
                    )
                ) { entrada ->
                    TaskScreen(
                        tareaTitulo = entrada.arguments?.getString(Screen.Tarea.ARG_TITULO).orEmpty(),
                        asignatura = entrada.arguments?.getString(Screen.Tarea.ARG_ASIGNATURA).orEmpty(),
                        unidad = entrada.arguments?.getString(Screen.Tarea.ARG_UNIDAD).orEmpty(),
                        onVolver = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.Revisar.route,
                    arguments = listOf(
                        navArgument(Screen.Revisar.ARG_TITULO) { type = NavType.StringType },
                        navArgument(Screen.Revisar.ARG_ASIGNATURA) { type = NavType.StringType },
                        navArgument(Screen.Revisar.ARG_UNIDAD) { type = NavType.StringType }
                    )
                ) { entrada ->
                    MonitoreoScreen(
                        filtro = FiltroTarea(
                            tareaTitle = entrada.arguments?.getString(Screen.Revisar.ARG_TITULO).orEmpty(),
                            asignatura = entrada.arguments?.getString(Screen.Revisar.ARG_ASIGNATURA).orEmpty(),
                            unidadTitulo = entrada.arguments?.getString(Screen.Revisar.ARG_UNIDAD).orEmpty()
                        ),
                        onVolver = { navController.popBackStack() },
                        onRefrescar = { mainVm.sincronizar(manual = true) }
                    )
                }
                composable(Screen.Perfil.route) {
                    PerfilScreen(onVolver = { navController.popBackStack() })
                }
            }
        }
    }
}

/**
 * Las pestañas se cambian deslizando el dedo (izquierda/derecha).
 * Mientras se desliza, la página que sale se achica y se desvanece un poco.
 */
@Composable
private fun PestanasDeslizables(
    pagerState: PagerState,
    pestanas: List<Pestana>,
    usuario: Usuario,
    sincronizando: Boolean,
    onRefrescar: () -> Unit,
    onAbrirAsignatura: (Int, String) -> Unit,
    onAbrirPerfil: () -> Unit,
    onCerrarSesion: () -> Unit,
    ultimaSincronizacion: Long?,
    usuariosEnLinea: Boolean?,
    academicoEnLinea: Boolean?
) {
    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { pagina ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val desplazamiento = ((pagerState.currentPage - pagina) + pagerState.currentPageOffsetFraction)
                        .absoluteValue
                        .coerceIn(0f, 1f)
                    val escala = 1f - 0.08f * desplazamiento
                    scaleX = escala
                    scaleY = escala
                    alpha = 1f - 0.5f * desplazamiento
                }
        ) {
            when (pestanas[pagina]) {
                Pestana.INICIO -> HomeScreen(
                    usuario = usuario,
                    sincronizando = sincronizando,
                    onRefrescar = onRefrescar,
                    onAbrirAsignatura = onAbrirAsignatura
                )
                Pestana.MIS_NOTAS, Pestana.PUPILO -> MisNotasScreen(onRefrescar = onRefrescar)
                Pestana.AVANCES -> MonitoreoScreen(filtro = null, onVolver = null, onRefrescar = onRefrescar)
                Pestana.INFORMES -> InformesScreen(onRefrescar = onRefrescar)
                Pestana.USUARIOS -> AdminUsuariosScreen(onRefrescar = onRefrescar)
                Pestana.AJUSTES -> SettingsScreen(
                    usuario = usuario,
                    sincronizando = sincronizando,
                    ultimaSincronizacion = ultimaSincronizacion,
                    usuariosEnLinea = usuariosEnLinea,
                    academicoEnLinea = academicoEnLinea,
                    onSincronizar = onRefrescar,
                    onEditarPerfil = onAbrirPerfil,
                    onCerrarSesion = onCerrarSesion
                )
            }
        }
    }
}
