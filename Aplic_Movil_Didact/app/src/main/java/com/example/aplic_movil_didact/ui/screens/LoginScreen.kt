package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.BotonCargando
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.LogoMpaz
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.viewmodels.LoginViewModel
import kotlinx.coroutines.delay

@Composable
fun LoginScreen(
    emailDevuelto: String,
    onEmailDevueltoUsado: () -> Unit,
    onLoginExitoso: () -> Unit,
    onIrARegistro: () -> Unit,
    onIrARecuperar: (String) -> Unit,
    vm: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    // Cuando el login es correcto se navega UNA sola vez
    LaunchedEffect(estado.usuarioLogueado) {
        if (estado.usuarioLogueado != null) {
            vm.navegacionConsumida()
            onLoginExitoso()
        }
    }
    // Volviendo del registro o de recuperar contraseña: se deja el correo escrito
    LaunchedEffect(emailDevuelto) {
        if (emailDevuelto.isNotBlank()) {
            vm.precargarEmail(emailDevuelto)
            onEmailDevueltoUsado()
            snackbar.showSnackbar("Listo, ahora ingresa con tu contraseña")
        }
    }
    LaunchedEffect(estado.mensajeError) {
        estado.mensajeError?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    // Animación de entrada: primero el logo (rebote) y después el formulario
    var logoVisible by remember { mutableStateOf(false) }
    var formVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        logoVisible = true
        delay(350)
        formVisible = true
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = logoVisible,
                enter = fadeIn(tween(500)) + scaleIn(
                    initialScale = 0.4f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
                )
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LogoMpaz(tamano = 110.dp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("MPAZ PRO 2°", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "Escuela Escritora Marcela Paz",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            AnimatedVisibility(
                visible = formVisible,
                enter = slideInVertically(initialOffsetY = { it / 2 }, animationSpec = tween(500, easing = EaseOutCubic)) +
                        fadeIn(tween(500))
            ) {
                Column(modifier = Modifier.sacudir(estado.intentosFallidos)) {
                    CampoTexto(
                        valor = estado.email,
                        onCambio = vm::onEmailChange,
                        etiqueta = "Correo del colegio",
                        icono = Icons.Filled.Email,
                        error = estado.emailError,
                        ayuda = "Ej: nombre.apellido@emp.cl",
                        teclado = KeyboardType.Email
                    )
                    CampoTexto(
                        valor = estado.password,
                        onCambio = vm::onPasswordChange,
                        etiqueta = "Contraseña",
                        icono = Icons.Filled.Lock,
                        error = estado.passwordError,
                        esPassword = true,
                        passwordVisible = estado.passwordVisible,
                        onTogglePassword = vm::togglePasswordVisible,
                        teclado = KeyboardType.Password,
                        accionTeclado = ImeAction.Done,
                        onAccion = vm::login
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BotonCargando(
                        texto = "Ingresar",
                        cargando = estado.cargando,
                        onClick = vm::login,
                        icono = Icons.AutoMirrored.Filled.Login,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { onIrARecuperar(estado.email) }) { Text("¿Olvidaste tu contraseña?") }
                        TextButton(onClick = onIrARegistro) { Text("Crear cuenta") }
                    }
                    Text(
                        "Cuentas de prueba: ana.garcia@emp.cl · patricia.garcia@apoderado.cl · profesor@docente.cl · " +
                                "utp@utp.cl · admin@admin.cl (clave 123456)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }
        }
    }
}
