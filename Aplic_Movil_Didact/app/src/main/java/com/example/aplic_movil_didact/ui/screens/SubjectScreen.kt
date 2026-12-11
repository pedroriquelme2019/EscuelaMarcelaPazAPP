package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.BotonRebote
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.NotaBadge
<<<<<<< HEAD
import com.example.aplic_movil_didact.viewmodels.AsignaturaViewModel
import com.example.aplic_movil_didact.viewmodels.TareaConEstado
import com.example.aplic_movil_didact.viewmodels.UnidadConTareas
=======
<<<<<<< HEAD
import com.example.aplic_movil_didact.viewmodels.AsignaturaViewModel
import com.example.aplic_movil_didact.viewmodels.TareaConEstado
import com.example.aplic_movil_didact.viewmodels.UnidadConTareas
=======
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.viewmodels.ContentViewModel
import com.example.aplic_movil_didact.viewmodels.SesionUsuario
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

/** Detalle de una asignatura: las unidades se recorren deslizando (pestañas + HorizontalPager). */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubjectScreen(
    asignaturaId: Int,
    asignaturaNombre: String,
    onVolver: () -> Unit,
    onIniciarTarea: (String, String, String) -> Unit,
    onRevisarTarea: (String, String, String) -> Unit,
    vm: AsignaturaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    LaunchedEffect(asignaturaId) { vm.cargar(asignaturaId, asignaturaNombre) }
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
                title = { Text(asignaturaNombre, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            estado.cargando -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            estado.unidades.isEmpty() -> Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No hay unidades habilitadas.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            else -> {
                val unidades = estado.unidades
                val pagerState = rememberPagerState(pageCount = { unidades.size })
                val scope = rememberCoroutineScope()
                Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                    ScrollableTabRow(
                        selectedTabIndex = pagerState.currentPage.coerceAtMost(unidades.lastIndex),
                        edgePadding = 16.dp
                    ) {
                        unidades.forEachIndexed { index, u ->
                            Tab(
                                selected = pagerState.currentPage == index,
                                onClick = { scope.launch { pagerState.animateScrollToPage(index) } },
                                text = { Text(u.unidad.titulo.substringBefore(" · ")) }
                            )
                        }
                    }
                    if (unidades.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Swipe, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Desliza para cambiar de unidad", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize(),
                        key = { unidades[it].unidad.id }
                    ) { pagina ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val d = ((pagerState.currentPage - pagina) + pagerState.currentPageOffsetFraction)
                                        .absoluteValue.coerceIn(0f, 1f)
                                    alpha = 1f - 0.4f * d
                                    scaleX = 1f - 0.06f * d
                                    scaleY = 1f - 0.06f * d
                                }
                        ) {
                            UnidadPagina(
                                unidadConTareas = unidades[pagina],
                                asignaturaNombre = asignaturaNombre,
                                esEstudiante = estado.esEstudiante,
                                puedeHabilitar = estado.puedeHabilitar,
                                puedeCalificar = estado.puedeCalificar,
                                onToggle = { vm.toggleUnidad(unidades[pagina].unidad) },
                                onIniciarTarea = onIniciarTarea,
                                onRevisarTarea = onRevisarTarea
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UnidadPagina(
    unidadConTareas: UnidadConTareas,
    asignaturaNombre: String,
    esEstudiante: Boolean,
    puedeHabilitar: Boolean,
    puedeCalificar: Boolean,
    onToggle: () -> Unit,
    onIniciarTarea: (String, String, String) -> Unit,
    onRevisarTarea: (String, String, String) -> Unit
) {
    val unidad = unidadConTareas.unidad
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                modifier = Modifier.fillMaxWidth().alpha(if (unidad.habilitada) 1f else 0.6f),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(unidad.titulo, style = MaterialTheme.typography.titleMedium)
                        if (puedeHabilitar && !unidad.habilitada) {
                            Text("Deshabilitada para estudiantes", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (puedeHabilitar) Switch(checked = unidad.habilitada, onCheckedChange = { onToggle() })
                }
            }
        }
        itemsIndexed(unidadConTareas.tareas, key = { _, t -> t.tarea.titulo }) { index, tareaConEstado ->
            // Animación de entrada escalonada de las tareas
            var visible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                delay(60L * index)
                visible = true
            }
            AnimatedVisibility(visible = visible, enter = fadeIn() + slideInVertically(initialOffsetY = { it / 3 })) {
                val t = tareaConEstado.tarea
                if (esEstudiante) {
                    TareaEstudianteCard(tareaConEstado) { onIniciarTarea(t.titulo, asignaturaNombre, unidad.titulo) }
                } else {
                    TareaDocenteCard(
                        tareaConEstado = tareaConEstado,
                        textoBoton = if (puedeCalificar) "Revisar" else "Ver entregas",
                        onRevisar = { onRevisarTarea(t.titulo, asignaturaNombre, unidad.titulo) }
                    )
                }
            }
        }
    }
}

/** Vista del estudiante: "Iniciar" si no la ha hecho, o "Entregada" + nota si ya la entregó. */
@Composable
private fun TareaEstudianteCard(tareaConEstado: TareaConEstado, onAbrir: () -> Unit) {
    val entrega = tareaConEstado.entregaPropia
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tareaConEstado.tarea.titulo,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                when {
                    entrega == null -> {}
                    entrega.calificada && entrega.calificacion != null -> NotaBadge(entrega.calificacion)
                    entrega.pendiente -> EstadoChip("Por enviar", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    else -> EstadoChip("En revisión", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(tareaConEstado.tarea.descripcion, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.height(10.dp))
            if (entrega == null) {
                BotonRebote(onClick = onAbrir, modifier = Modifier.align(Alignment.End)) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Iniciar")
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (entrega.pendiente) Icons.Filled.CloudUpload else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (entrega.pendiente) "Guardada, se enviará al volver la conexión" else "Entregada",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedButton(onClick = onAbrir) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Ver")
                    }
                }
            }
        }
    }
}

/** Vista docente/UTP: cuántos entregaron, cuántas faltan por calificar y el promedio. */
@Composable
private fun TareaDocenteCard(tareaConEstado: TareaConEstado, textoBoton: String, onRevisar: () -> Unit) {
    val progreso by animateFloatAsState(targetValue = tareaConEstado.progreso, label = "progresoEntregas")
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    tareaConEstado.tarea.titulo,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                tareaConEstado.promedio?.let {
                    Text("Promedio ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    NotaBadge(it)
                }
            }
            Text(tareaConEstado.tarea.descripcion, style = MaterialTheme.typography.bodyMedium)
            Text(
                "Entregaron ${tareaConEstado.entregaron} de ${tareaConEstado.totalEstudiantes} estudiantes",
                style = MaterialTheme.typography.titleSmall
            )
            LinearProgressIndicator(progress = { progreso }, modifier = Modifier.fillMaxWidth())
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Calificadas: ${tareaConEstado.calificadas} · Por revisar: ${tareaConEstado.porRevisar}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (tareaConEstado.porRevisar > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                BotonRebote(onClick = onRevisar) {
                    Icon(Icons.Filled.RateReview, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(textoBoton)
                }
            }
        }
    }
}
