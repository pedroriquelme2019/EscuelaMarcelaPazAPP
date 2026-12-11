package com.example.aplic_movil_didact.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.ConfirmarDialog
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.EstadoVacio
import com.example.aplic_movil_didact.utils.formatoFecha
import com.example.aplic_movil_didact.viewmodels.InformesUiState
import com.example.aplic_movil_didact.viewmodels.InformesViewModel

/**
 * Informes pedagógicos.
 * - UTP: solicita (de una asignatura o del curso completo), lee las respuestas y puede cancelar.
 * - Docente: ve las solicitudes; el informe viene pre-armado con los datos y lo envía a UTP.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InformesScreen(
    onRefrescar: () -> Unit,
    vm: InformesViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Informes pedagógicos")
                        Text(
                            if (estado.puedeSolicitar) "Solicitados por UTP" else "${estado.pendientes} por responder",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = { IconButton(onClick = onRefrescar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") } }
            )
        },
        floatingActionButton = {
            if (estado.puedeSolicitar) {
                ExtendedFloatingActionButton(
                    onClick = vm::abrirSolicitud,
                    icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                    text = { Text("Solicitar informe") }
                )
            }
        }
    ) { innerPadding ->
        if (estado.informes.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize().padding(innerPadding), verticalArrangement = Arrangement.Center) {
                EstadoVacio(
                    Icons.AutoMirrored.Filled.Assignment,
                    "No hay informes",
                    if (estado.puedeSolicitar) "Usa \"Solicitar informe\" para pedirle un informe pedagógico al docente"
                    else "Cuando UTP solicite un informe pedagógico aparecerá aquí"
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                items(estado.informes, key = { it.id }) { informe ->
                    InformeCard(
                        informe = informe,
                        puedeResponder = estado.puedeResponder,
                        puedeEliminar = estado.puedeSolicitar && !informe.enviado,
                        modifier = Modifier.animateItem(),
                        onResponder = { vm.abrirRespuesta(informe) },
                        onVer = { vm.ver(informe) },
                        onEliminar = { vm.pedirEliminar(informe) }
                    )
                }
            }
        }
    }

    if (estado.mostrarSolicitud) SolicitarInformeDialog(estado, vm)
    estado.informeAResponder?.let { ResponderInformeDialog(it, estado, vm) }
    estado.informeAVer?.let { informe ->
        AlertDialog(
            onDismissRequest = vm::cerrarVer,
            title = { Text("Informe · ${informe.asignatura}") },
            text = {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(informe.contenido ?: "Todavía no hay respuesta del docente.", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = { TextButton(onClick = vm::cerrarVer) { Text("Cerrar") } }
        )
    }
    estado.informeAEliminar?.let { informe ->
        ConfirmarDialog(
            titulo = "Cancelar solicitud",
            mensaje = "Se eliminará la solicitud de informe de ${informe.asignatura}.",
            textoConfirmar = "Eliminar",
            icono = Icons.Filled.Delete,
            onConfirmar = vm::confirmarEliminar,
            onCancelar = vm::cancelarEliminar
        )
    }
}

@Composable
private fun InformeCard(
    informe: InformeEntity,
    puedeResponder: Boolean,
    puedeEliminar: Boolean,
    modifier: Modifier = Modifier,
    onResponder: () -> Unit,
    onVer: () -> Unit,
    onEliminar: () -> Unit
) {
    ElevatedCard(
        onClick = { if (informe.enviado) onVer() else if (puedeResponder) onResponder() else onVer() },
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(informe.asignatura, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                when {
                    informe.pendiente -> EstadoChip("Sin sincronizar", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    informe.enviado -> EstadoChip("Respondido", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                    else -> EstadoChip("Pendiente", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                }
            }
            Text(
                "Solicitado por ${informe.solicitadoPor} el ${formatoFecha(informe.fechaSolicitud)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (informe.indicaciones.isNotBlank()) Text("Indicaciones: ${informe.indicaciones}", style = MaterialTheme.typography.bodySmall)
            informe.fechaRespuesta?.let {
                Text(
                    "Respondido por ${informe.respondidoPor ?: "docente"} el ${formatoFecha(it)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (puedeEliminar) {
                    TextButton(onClick = onEliminar) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Cancelar")
                    }
                }
                if (!informe.enviado && puedeResponder) {
                    FilledTonalButton(onClick = onResponder) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Responder")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SolicitarInformeDialog(estado: InformesUiState, vm: InformesViewModel) {
    var expandido by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = vm::cerrarSolicitud,
        title = { Text("Solicitar informe pedagógico") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExposedDropdownMenuBox(expanded = expandido, onExpandedChange = { expandido = it }) {
                    OutlinedTextField(
                        value = estado.asignaturaSeleccionada,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Asignatura") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido) },
                        modifier = Modifier.fillMaxWidth().menuAnchor()
                    )
                    ExposedDropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                        estado.opcionesAsignatura.forEach { opcion ->
                            DropdownMenuItem(
                                text = { Text(opcion) },
                                onClick = {
                                    vm.onAsignaturaSeleccionada(opcion)
                                    expandido = false
                                }
                            )
                        }
                    }
                }
                CampoTexto(
                    valor = estado.indicaciones,
                    onCambio = vm::onIndicacionesChange,
                    etiqueta = "Indicaciones (opcional)",
                    icono = Icons.Filled.Edit,
                    error = estado.indicacionesError,
                    lineas = 2
                )
            }
        },
        confirmButton = { Button(onClick = vm::solicitar, enabled = !estado.guardando) { Text("Solicitar") } },
        dismissButton = { TextButton(onClick = vm::cerrarSolicitud) { Text("Cancelar") } }
    )
}

@Composable
private fun ResponderInformeDialog(informe: InformeEntity, estado: InformesUiState, vm: InformesViewModel) {
    AlertDialog(
        onDismissRequest = vm::cerrarRespuesta,
        title = { Text("Informe · ${informe.asignatura}") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "El resumen de entregas y notas se llenó solo. Completa tus observaciones antes de enviarlo.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                CampoTexto(
                    valor = estado.borrador,
                    onCambio = vm::onBorradorChange,
                    etiqueta = "Contenido del informe",
                    icono = Icons.Filled.Description,
                    error = estado.borradorError,
                    lineas = 10
                )
            }
        },
        confirmButton = { Button(onClick = vm::enviarRespuesta, enabled = !estado.guardando) { Text("Enviar a UTP") } },
        dismissButton = { TextButton(onClick = vm::cerrarRespuesta) { Text("Cancelar") } }
    )
}
