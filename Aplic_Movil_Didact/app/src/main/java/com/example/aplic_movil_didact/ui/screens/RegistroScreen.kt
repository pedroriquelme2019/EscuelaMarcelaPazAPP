package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.ui.components.BotonCargando
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.viewmodels.RegistroViewModel

/** Registro de usuarios (solo estudiantes y apoderados; el personal lo crea el administrador). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroScreen(
    onVolver: () -> Unit,
    onRegistrado: (String) -> Unit,
    vm: RegistroViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.registrado) {
        estado.registrado?.let { email ->
            vm.navegacionConsumida()
            onRegistrado(email)
        }
    }
    LaunchedEffect(estado.mensajeError) {
        estado.mensajeError?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Crear cuenta") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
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
                .padding(horizontal = 24.dp, vertical = 8.dp)
                .sacudir(estado.intentosFallidos),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                "Pueden registrarse estudiantes (${Rol.Estudiante.dominio}) y apoderados (${Rol.Apoderado.dominio}).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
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
                valor = estado.email,
                onCambio = vm::onEmailChange,
                etiqueta = "Correo del colegio",
                icono = Icons.Filled.Email,
                error = estado.emailError,
                ayuda = "Estudiantes: @emp.cl · Apoderados: @apoderado.cl",
                teclado = KeyboardType.Email
            )
            // Solo el apoderado indica a qué estudiante sigue (aparece con animación)
            AnimatedVisibility(
                visible = estado.esApoderado,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                CampoTexto(
                    valor = estado.emailPupilo,
                    onCambio = vm::onEmailPupiloChange,
                    etiqueta = "Correo de tu pupilo (estudiante)",
                    icono = Icons.Filled.ChildCare,
                    error = estado.emailPupiloError,
                    placeholder = "nombre.apellido@emp.cl",
                    teclado = KeyboardType.Email
                )
            }
            CampoTexto(
                valor = estado.telefono,
                onCambio = vm::onTelefonoChange,
                etiqueta = "Teléfono (opcional)",
                icono = Icons.Filled.Phone,
                error = estado.telefonoError,
                placeholder = "9 1234 5678",
                teclado = KeyboardType.Phone
            )
            CampoTexto(
                valor = estado.password,
                onCambio = vm::onPasswordChange,
                etiqueta = "Contraseña",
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
                etiqueta = "Repite la contraseña",
                icono = Icons.Filled.LockOpen,
                error = estado.confirmacionError,
                esPassword = true,
                passwordVisible = estado.passwordVisible,
                onTogglePassword = vm::togglePasswordVisible,
                teclado = KeyboardType.Password,
                accionTeclado = ImeAction.Done,
                onAccion = vm::registrar
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = estado.aceptaTerminos, onCheckedChange = vm::onTerminosChange)
                Text(
                    "Acepto que la escuela use mis datos solo para fines académicos",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            estado.terminosError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            BotonCargando(
                texto = "Crear cuenta",
                cargando = estado.cargando,
                onClick = vm::registrar,
                icono = Icons.Filled.PersonAdd,
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(50.dp)
            )
        }
    }
}