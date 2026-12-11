package com.example.aplic_movil_didact

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.IntOffset
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.aplic_movil_didact.navigation.Screen
import com.example.aplic_movil_didact.ui.screens.LoginScreen
import com.example.aplic_movil_didact.ui.screens.MainScreen
import com.example.aplic_movil_didact.ui.screens.RecuperarScreen
import com.example.aplic_movil_didact.ui.screens.RegistroScreen
import com.example.aplic_movil_didact.ui.theme.MpazTheme

// Transiciones entre pantallas (animación al navegar)
private val deslizar = tween<IntOffset>(320)
private val desvanecer = tween<Float>(320)
val entrarAdelante = slideInHorizontally(deslizar) { it } + fadeIn(desvanecer)
val salirAdelante = slideOutHorizontally(deslizar) { -it / 3 } + fadeOut(desvanecer)
val entrarAtras = slideInHorizontally(deslizar) { -it / 3 } + fadeIn(desvanecer)
val salirAtras = slideOutHorizontally(deslizar) { it } + fadeOut(desvanecer)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MpazTheme {
                AppNavigation()
            }
        }
    }
}

/** Navegación de afuera: login, registro, recuperar contraseña y la app principal. */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Login.route,
        enterTransition = { entrarAdelante },
        exitTransition = { salirAdelante },
        popEnterTransition = { entrarAtras },
        popExitTransition = { salirAtras }
    ) {
        composable(Screen.Login.route) { entrada ->
            val emailDevuelto by entrada.savedStateHandle
                .getStateFlow(Screen.CLAVE_EMAIL_DEVUELTO, "")
                .collectAsStateWithLifecycle()
            LoginScreen(
                emailDevuelto = emailDevuelto,
                onEmailDevueltoUsado = { entrada.savedStateHandle[Screen.CLAVE_EMAIL_DEVUELTO] = "" },
                onLoginExitoso = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onIrARegistro = { navController.navigate(Screen.Registro.route) },
                onIrARecuperar = { email -> navController.navigate(Screen.Recuperar.conEmail(email)) }
            )
        }

        composable(Screen.Registro.route) {
            RegistroScreen(
                onVolver = { navController.popBackStack() },
                onRegistrado = { email ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(Screen.CLAVE_EMAIL_DEVUELTO, email)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.Recuperar.route,
            arguments = listOf(navArgument(Screen.Recuperar.ARG_EMAIL) {
                type = NavType.StringType
                defaultValue = ""
            })
        ) { entrada ->
            RecuperarScreen(
                emailInicial = entrada.arguments?.getString(Screen.Recuperar.ARG_EMAIL).orEmpty(),
                onVolver = { navController.popBackStack() },
                onListo = { email ->
                    navController.previousBackStackEntry?.savedStateHandle?.set(Screen.CLAVE_EMAIL_DEVUELTO, email)
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Main.route) {
            MainScreen(
                onSesionCerrada = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}
