package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.AvatarUsuario
import com.example.aplic_movil_didact.ui.components.BotonCargando
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.rememberTomarFoto
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.viewmodels.PerfilViewModel

/** Modificación de perfil: datos, foto con la CÁMARA y cambio de contraseña. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    onVolver: () -> Unit,
    vm: PerfilViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val usuario = estado.usuario

    LaunchedEffect(estado.mensaje, estado.mensajeError) {
        val mensaje = estado.mensajeError ?: estado.mensaje
        if (mensaje != null) {
            snackbar.showSnackbar(mensaje)
            vm.mensajeMostrado()
        }
    }

    val tomarFoto = rememberTomarFoto(prefijo = "perfil", onFoto = vm::onFotoTomada, onPermiso = vm::onPermisoCamara)

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Mi perfil") },
                navigationIcon = {
                    IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .sacudir(estado.intentosFallidos),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Foto de perfil (cámara)
            Box(contentAlignment = Alignment.BottomEnd) {
                AvatarUsuario(usuario?.iniciales() ?: "?", estado.fotoPath, tamano = 112.dp)
                FilledTonalIconButton(onClick = tomarFoto) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Tomar foto de perfil")
                }
            }
            if (estado.fotoPath != null) {
                TextButton(onClick = vm::quitarFoto) {
                    Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Quitar foto")
                }
            }
            AnimatedVisibility(visible = estado.permisoCamaraDenegado) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Permiso de cámara denegado. Puedes activarlo en Ajustes del teléfono.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(usuario?.descripcionCorta().orEmpty(), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.height(16.dp))

            CampoTexto(
                valor = usuario?.email.orEmpty(),
                onCambio = {},
                etiqueta = "Correo (no se puede cambiar)",
                icono = Icons.Filled.Email,
                habilitado = false
            )
            CampoTexto(
                valor = estado.nombre,
                onCambio = vm::onNombreChange,
                etiqueta = "Nombre completo",
                icono = Icons.Filled.Person,
                error = estado.nombreError,
                capitalizacion = KeyboardCapitalization.Words
            )
            CampoTexto(
                valor = estado.telefono,
                onCambio = vm::onTelefonoChange,
                etiqueta = "Teléfono (opcional)",
                icono = Icons.Filled.Phone,
                error = estado.telefonoError,
                placeholder = "9 1234 5678",
                teclado = KeyboardType.Phone
            )
            BotonCargando(
                texto = "Guardar perfil",
                cargando = estado.guardando && !estado.mostrarCambioPassword,
                onClick = vm::guardar,
                icono = Icons.Filled.Save,
                enabled = estado.hayCambios,
                modifier = Modifier.fillMaxWidth().height(50.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            OutlinedButton(onClick = vm::toggleCambioPassword, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (estado.mostrarCambioPassword) "Cancelar cambio de contraseña" else "Cambiar contraseña")
            }
            AnimatedVisibility(
                visible = estado.mostrarCambioPassword,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    CampoTexto(
                        valor = estado.passwordActual, onCambio = vm::onPasswordActualChange, etiqueta = "Contraseña actual",
                        icono = Icons.Filled.Lock, error = estado.passwordActualError, esPassword = true, teclado = KeyboardType.Password
                    )
                    CampoTexto(
                        valor = estado.passwordNueva, onCambio = vm::onPasswordNuevaChange, etiqueta = "Nueva contraseña",
                        icono = Icons.Filled.LockOpen, error = estado.passwordNuevaError, ayuda = "Mínimo 6 caracteres, con letras y números",
                        esPassword = true, teclado = KeyboardType.Password
                    )
                    CampoTexto(
                        valor = estado.confirmacion, onCambio = vm::onConfirmacionChange, etiqueta = "Repite la nueva contraseña",
                        icono = Icons.Filled.LockOpen, error = estado.confirmacionError, esPassword = true, teclado = KeyboardType.Password
                    )
                    BotonCargando(
                        texto = "Cambiar contraseña",
                        cargando = estado.guardando,
                        onClick = vm::cambiarPassword,
                        icono = Icons.Filled.Key,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
