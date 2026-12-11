package com.example.aplic_movil_didact.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.BotonCargando
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.viewmodels.PasoRecuperacion
import com.example.aplic_movil_didact.viewmodels.RecuperarViewModel

/**
 * Recuperación de contraseña en 2 pasos. El código llega como NOTIFICACIÓN
 * (por eso aquí se pide el permiso de notificaciones en Android 13+).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecuperarScreen(
    emailInicial: String,
    onVolver: () -> Unit,
    onListo: (String) -> Unit,
    vm: RecuperarViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(Unit) { vm.precargarEmail(emailInicial) }
    LaunchedEffect(estado.mensajeError, estado.mensajeInfo) {
        val mensaje = estado.mensajeError ?: estado.mensajeInfo
        if (mensaje != null) {
            snackbar.showSnackbar(mensaje)
            vm.mensajeMostrado()
        }
    }

    // Pide el permiso de notificaciones y, con o sin permiso, sigue con el envío del código
    val permisoNotificaciones = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        vm.solicitarCodigo()
    }
    val pedirCodigo: () -> Unit = {
        val necesitaPermiso = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        if (necesitaPermiso) permisoNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.solicitarCodigo()
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        // Animación: cada paso entra deslizándose desde la derecha
        AnimatedContent(
            targetState = estado.paso,
            transitionSpec = { (slideInHorizontally { it } + fadeIn()) togetherWith (slideOutHorizontally { -it / 3 } + fadeOut()) },
            label = "pasoRecuperacion",
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) { paso ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
                    .sacudir(estado.intentosFallidos),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                when (paso) {
                    PasoRecuperacion.SOLICITAR -> {
                        Text(
                            "Escribe tu correo y te enviaremos un código de 6 números en una notificación.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CampoTexto(
                            valor = estado.email,
                            onCambio = vm::onEmailChange,
                            etiqueta = "Correo del colegio",
                            icono = Icons.Filled.Email,
                            error = estado.emailError,
                            teclado = KeyboardType.Email,
                            accionTeclado = ImeAction.Done,
                            onAccion = pedirCodigo
                        )
                        BotonCargando(
                            texto = "Enviar código",
                            cargando = estado.cargando,
                            onClick = pedirCodigo,
                            icono = Icons.AutoMirrored.Filled.Send,
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        )
                    }

                    PasoRecuperacion.RESTABLECER -> {
                        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    estado.codigoEnPantalla?.let { "Tu código es: $it" }
                                        ?: "Revisa la notificación con tu código (vence en 10 minutos).",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        CampoTexto(
                            valor = estado.codigo,
                            onCambio = vm::onCodigoChange,
                            etiqueta = "Código de 6 números",
                            icono = Icons.Filled.Dialpad,
                            error = estado.codigoError,
                            teclado = KeyboardType.NumberPassword
                        )
                        CampoTexto(
                            valor = estado.password,
                            onCambio = vm::onPasswordChange,
                            etiqueta = "Nueva contraseña",
                            icono = Icons.Filled.Lock,
                            error = estado.passwordError,
                            ayuda = "Mínimo 6 caracteres, con letras y números",
                            esPassword = true,
                            passwordVisible = estado.passwordVisible,
                            onTogglePassword = vm::togglePasswordVisible,
                            teclado = KeyboardType.Password
                        )
                        CampoTexto(
                            valor = estado.confirmacion,
                            onCambio = vm::onConfirmacionChange,
                            etiqueta = "Repite la nueva contraseña",
                            icono = Icons.Filled.LockOpen,
                            error = estado.confirmacionError,
                            esPassword = true,
                            passwordVisible = estado.passwordVisible,
                            onTogglePassword = vm::togglePasswordVisible,
                            teclado = KeyboardType.Password,
                            accionTeclado = ImeAction.Done,
                            onAccion = vm::restablecer
                        )
                        BotonCargando(
                            texto = "Cambiar contraseña",
                            cargando = estado.cargando,
                            onClick = vm::restablecer,
                            icono = Icons.Filled.LockOpen,
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        )
                        TextButton(onClick = vm::volverAPedirCodigo, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                            Text("No me llegó el código")
                        }
                    }

                    PasoRecuperacion.LISTO -> {
                        Spacer(modifier = Modifier.height(32.dp))
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(80.dp).align(Alignment.CenterHorizontally)
                        )
                        Text(
                            "¡Contraseña actualizada!",
                            style = MaterialTheme.typography.headlineSmall,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { onListo(estado.email) }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("Volver a iniciar sesión")
                        }
                    }
                }
            }
        }
    }
}
