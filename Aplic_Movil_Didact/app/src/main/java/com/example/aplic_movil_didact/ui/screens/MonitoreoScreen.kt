package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
<<<<<<< HEAD
=======
=======
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.ConfirmarDialog
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.EstadoVacio
import com.example.aplic_movil_didact.ui.components.FotoMiniatura
import com.example.aplic_movil_didact.ui.components.NotaBadge
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.utils.formatoFecha
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import com.example.aplic_movil_didact.viewmodels.FiltroEstado
import com.example.aplic_movil_didact.viewmodels.FiltroTarea
import com.example.aplic_movil_didact.viewmodels.RevisionUiState
import com.example.aplic_movil_didact.viewmodels.RevisionViewModel
<<<<<<< HEAD
=======
=======
import com.example.aplic_movil_didact.viewmodels.ContentViewModel

/** Si viene un filtro, la pantalla muestra solo las entregas de esa tarea (botón "Revisar"). */
data class FiltroTarea(val tareaTitle: String, val asignatura: String, val unidadTitulo: String)

private enum class FiltroEstado(val label: String) { TODAS("Todas"), PENDIENTES("Por revisar"), CALIFICADAS("Calificadas") }
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

/**
 * Revisión de avances.
 * - Pestaña "Avances": todas las entregas agrupadas por asignatura, con filtro.
 * - Botón "Revisar" de una tarea: solo esa tarea + cuántos la hicieron + quiénes faltan.
 * El docente califica y puede devolver; UTP solo mira.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitoreoScreen(
    filtro: FiltroTarea?,
    onVolver: (() -> Unit)?,
    onRefrescar: () -> Unit,
    vm: RevisionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    LaunchedEffect(filtro) { vm.cargar(filtro) }
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val resumen = estado.resumen

<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    LaunchedEffect(estado.mensaje) {
        estado.mensaje?.let {
            snackbar.showSnackbar(it)
            vm.mensajeMostrado()
<<<<<<< HEAD
=======
=======
    var entregaSeleccionadaId by rememberSaveable { mutableStateOf<Int?>(null) }
    var filtroEstadoNombre by rememberSaveable { mutableStateOf(FiltroEstado.TODAS.name) }
    val filtroEstado = FiltroEstado.valueOf(filtroEstadoNombre)
    val entregaSeleccionada = todas.firstOrNull { it.id == entregaSeleccionadaId }

    val entregas = remember(todas, filtro) {
        if (filtro == null) todas
        else todas.filter {
            it.tareaTitle == filtro.tareaTitle && it.asignatura == filtro.asignatura && it.unidadTitulo == filtro.unidadTitulo
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = {
                    if (filtro == null) {
                        Text("Revisión de avances")
                    } else {
                        Column {
                            Text("Revisar ${filtro.tareaTitle}")
                            Text(
                                "${filtro.asignatura} · ${filtro.unidadTitulo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (onVolver != null) {
                        IconButton(onClick = onVolver) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver") }
                    }
                },
                actions = {
                    IconButton(onClick = onRefrescar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            item(key = "resumen") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("Por revisar", resumen.pendientes.toString(), MaterialTheme.colorScheme.errorContainer,
                        MaterialTheme.colorScheme.onErrorContainer, Modifier.weight(1f))
                    StatCard("Calificadas", resumen.calificadas.toString(), MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.onPrimaryContainer, Modifier.weight(1f))
                    StatCard("Promedio", resumen.promedio?.let { Notas.formato(it) } ?: "–", MaterialTheme.colorScheme.secondaryContainer,
                        MaterialTheme.colorScheme.onSecondaryContainer, Modifier.weight(1f))
                }
            }
            if (filtro != null) {
                item(key = "quienes") {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Hicieron la tarea: ${resumen.entregaron} de ${resumen.totalEstudiantes} estudiantes",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            LinearProgressIndicator(
                                progress = { if (resumen.totalEstudiantes == 0) 0f else resumen.entregaron.toFloat() / resumen.totalEstudiantes },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text(
                                if (resumen.faltan.isEmpty()) "¡Todo el curso entregó!" else "Faltan: " + resumen.faltan.joinToString(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            item(key = "filtros") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FiltroEstado.entries.forEach { f ->
<<<<<<< HEAD
                        FilterChip(selected = estado.filtroEstado == f, onClick = { vm.cambiarFiltro(f) }, label = { Text(f.etiqueta) })
=======
<<<<<<< HEAD
                        FilterChip(selected = estado.filtroEstado == f, onClick = { vm.cambiarFiltro(f) }, label = { Text(f.etiqueta) })
=======
                        FilterChip(
                            selected = filtroEstado == f,
                            onClick = { filtroEstadoNombre = f.name },
                            label = { Text(f.label) }
                        )
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                    }
                }
            }
            if (estado.cargando) {
                item(key = "cargando") { CircularProgressIndicator() }
            } else if (resumen.grupos.isEmpty()) {
                item(key = "vacio") {
                    EstadoVacio(
                        Icons.Filled.Inbox,
                        if (resumen.total == 0) "Sin entregas aún" else "No hay entregas con este filtro",
                        "Las respuestas de los estudiantes aparecerán aquí apenas lleguen al servidor"
                    )
                }
            }
            resumen.grupos.forEach { grupo ->
                if (filtro == null) {
                    item(key = "titulo_${grupo.asignatura}") {
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).animateItem(), verticalAlignment = Alignment.CenterVertically) {
                            Text(grupo.asignatura, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            grupo.promedio?.let {
                                Text("Prom. ", style = MaterialTheme.typography.labelSmall)
                                NotaBadge(it)
                            }
                        }
                    }
                }
                items(grupo.entregas, key = { it.id }) { entrega ->
                    EntregaCard(
                        entrega = entrega,
                        mostrarTarea = filtro == null,
                        modifier = Modifier.animateItem(),
<<<<<<< HEAD
                        onClick = { vm.seleccionar(entrega) }
=======
<<<<<<< HEAD
                        onClick = { vm.seleccionar(entrega) }
=======
                        onClick = { entregaSeleccionadaId = entrega.id }
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                    )
                }
            }
        }
    }

<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    if (estado.entregaSeleccionada != null) {
        DetalleEntregaDialog(estado = estado, vm = vm)
    }
    if (estado.confirmarDevolucion) {
        ConfirmarDialog(
            titulo = "Devolver entrega",
            mensaje = "Se borrará la entrega y el estudiante podrá enviarla de nuevo. ¿Seguro?",
            textoConfirmar = "Devolver",
            icono = Icons.Filled.Replay,
            onConfirmar = vm::confirmarDevolucion,
            onCancelar = vm::cancelarDevolucion
<<<<<<< HEAD
=======
=======
    entregaSeleccionada?.let { entrega ->
        CalificacionDialog(
            entrega = entrega,
            soloLectura = !puedeCalificar,
            onDismiss = { entregaSeleccionadaId = null },
            onGuardar = { nota, obs ->
                contentViewModel.calificarEntrega(entrega, nota, obs)
                entregaSeleccionadaId = null
            }
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
        )
    }
}

@Composable
private fun StatCard(etiqueta: String, valor: String, fondo: Color, texto: Color, modifier: Modifier) {
    Card(modifier = modifier, colors = CardDefaults.cardColors(containerColor = fondo)) {
        Column(modifier = Modifier.padding(12.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(valor, style = MaterialTheme.typography.headlineMedium, color = texto)
            Text(etiqueta, style = MaterialTheme.typography.labelMedium, color = texto)
        }
    }
}

@Composable
private fun EntregaCard(entrega: EntregaEntity, mostrarTarea: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "escalaEntrega"
    )
    ElevatedCard(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = modifier.fillMaxWidth().graphicsLayer { scaleX = escala; scaleY = escala }
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(entrega.estudianteNombre, style = MaterialTheme.typography.titleSmall)
                if (mostrarTarea) {
                    Text("${entrega.tareaTitle} · ${entrega.unidadTitulo}", style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text("Entregada: ${formatoFecha(entrega.fechaEntrega)}", style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                if (entrega.calificada && entrega.calificacion != null) NotaBadge(entrega.calificacion)
                else EstadoChip("Por revisar", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                if (entrega.pendiente) {
                    EstadoChip("Sin sincronizar", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                }
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
<<<<<<< HEAD
private fun DetalleEntregaDialog(estado: RevisionUiState, vm: RevisionViewModel) {
    val entrega = estado.entregaSeleccionada ?: return
=======
<<<<<<< HEAD
private fun DetalleEntregaDialog(estado: RevisionUiState, vm: RevisionViewModel) {
    val entrega = estado.entregaSeleccionada ?: return
=======
private fun CalificacionDialog(
    entrega: EntregaEntity,
    soloLectura: Boolean,
    onDismiss: () -> Unit,
    onGuardar: (Float, String) -> Unit
) {
    var notaTexto by rememberSaveable(entrega.id) { mutableStateOf(entrega.calificacion?.let { Notas.formato(it) } ?: "") }
    var observacion by rememberSaveable(entrega.id) { mutableStateOf(entrega.observacion ?: "") }
    var notaError by rememberSaveable(entrega.id) { mutableStateOf(false) }

>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    AlertDialog(
        onDismissRequest = vm::cerrarDetalle,
        title = { Text(if (estado.puedeCalificar) "Revisar entrega" else "Detalle de la entrega") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                    Column(modifier = Modifier.padding(12.dp).fillMaxWidth()) {
                        Text(entrega.estudianteNombre, style = MaterialTheme.typography.titleSmall)
                        Text("${entrega.tareaTitle} · ${entrega.asignatura}", style = MaterialTheme.typography.bodySmall)
                        Text(entrega.unidadTitulo, style = MaterialTheme.typography.labelSmall)
                    }
                }
                Text("Respuesta del estudiante:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(entrega.respuestaTexto.ifBlank { "(sin texto)" }, style = MaterialTheme.typography.bodySmall)
                entrega.fotoPath?.let { FotoMiniatura(it, modifier = Modifier.fillMaxWidth().height(160.dp)) }
                entrega.nombreArchivo?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
                HorizontalDivider()
                if (estado.puedeCalificar) {
                    // La nota se escribe con punto; si el teclado pone coma, el ViewModel la cambia
                    CampoTexto(
                        valor = estado.notaTexto,
                        onCambio = vm::onNotaChange,
                        etiqueta = "Nota (1.0 – 7.0)",
                        icono = Icons.Filled.Grade,
                        error = estado.notaError,
                        ayuda = "Se escribe con punto, ej: 5.8",
                        teclado = KeyboardType.Decimal
                    )
                    CampoTexto(
                        valor = estado.observacion,
                        onCambio = vm::onObservacionChange,
                        etiqueta = "Observación (opcional)",
                        icono = Icons.Filled.Edit,
                        error = estado.observacionError,
                        lineas = 2
                    )
                    if (estado.puedeDevolver) {
                        TextButton(onClick = vm::pedirDevolucion) {
                            Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Devolver para que la rehaga")
                        }
                    }
                } else {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Nota: ", style = MaterialTheme.typography.titleSmall)
                        if (entrega.calificada && entrega.calificacion != null) NotaBadge(entrega.calificacion)
                        else Text("sin calificar", style = MaterialTheme.typography.bodySmall)
                    }
                    if (!entrega.observacion.isNullOrBlank()) Text("Observación: ${entrega.observacion}", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            if (estado.puedeCalificar) {
                Button(onClick = vm::guardarCalificacion, enabled = !estado.guardando) { Text("Guardar nota") }
            } else {
                TextButton(onClick = vm::cerrarDetalle) { Text("Cerrar") }
            }
        },
        dismissButton = {
            if (estado.puedeCalificar) TextButton(onClick = vm::cerrarDetalle) { Text("Cancelar") }
        }
    )
}
