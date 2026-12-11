package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.ui.components.AvatarUsuario
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.viewmodels.HomeViewModel
<<<<<<< HEAD
=======
=======
import com.example.aplic_movil_didact.data.entity.AsignaturaEntity
import com.example.aplic_movil_didact.viewmodels.ContentViewModel
import com.example.aplic_movil_didact.viewmodels.SesionUsuario
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    usuario: Usuario,
    sincronizando: Boolean,
    onRefrescar: () -> Unit,
    onAbrirAsignatura: (Int, String) -> Unit,
    vm: HomeViewModel = viewModel(factory = AppViewModelProvider.Factory)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AvatarUsuario(usuario.iniciales(), usuario.fotoPath, tamano = 36.dp)
                        Spacer(modifier = Modifier.size(10.dp))
                        Column {
                            Text(usuario.saludo(), style = MaterialTheme.typography.titleMedium)
                            Text(
                                usuario.descripcionCorta(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    if (sincronizando) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp).padding(end = 4.dp), strokeWidth = 2.dp)
                    }
                    IconButton(onClick = { onRefrescar(); vm.cargarFeriados(forzar = true) }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            // Calendario con los feriados de la API externa
            item(key = "calendario") {
                CalendarioInstitucionalCard(
                    clavesFeriados = estado.clavesFeriados,
                    feriadosDe = estado::feriadosDe,
                    cargando = estado.cargandoFeriados,
                    error = estado.errorFeriados,
                    onReintentar = { vm.cargarFeriados(forzar = true) }
                )
            }
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
            item(key = "titulo") {
                Text(
                    if (estado.puedeHabilitar) "Asignaturas del curso (toca el ojo para habilitar)" else "Asignaturas",
                    style = MaterialTheme.typography.titleLarge
                )
            }
            if (estado.cargandoAsignaturas) {
                item(key = "cargando") {
                    Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
<<<<<<< HEAD
=======
                }
            } else if (estado.asignaturas.isEmpty()) {
                item(key = "vacio") {
                    Text("No hay asignaturas habilitadas por ahora.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(estado.asignaturas, key = { it.id }) { asignatura ->
                AsignaturaCard(
                    asignatura = asignatura,
                    puedeHabilitar = estado.puedeHabilitar,
                    modifier = Modifier.animateItem(),
                    onClick = { onAbrirAsignatura(asignatura.id, asignatura.nombre) },
                    onToggle = { vm.toggleAsignatura(asignatura) }
                )
=======
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(innerPadding)
            ) {
                // Calendario institucional
                item(key = "calendario") {
                    CalendarioInstitucionalCard(feriados = estadoRemoto.feriados)
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                }
            } else if (estado.asignaturas.isEmpty()) {
                item(key = "vacio") {
                    Text("No hay asignaturas habilitadas por ahora.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
            }
            items(estado.asignaturas, key = { it.id }) { asignatura ->
                AsignaturaCard(
                    asignatura = asignatura,
                    puedeHabilitar = estado.puedeHabilitar,
                    modifier = Modifier.animateItem(),
                    onClick = { onAbrirAsignatura(asignatura.id, asignatura.nombre) },
                    onToggle = { vm.toggleAsignatura(asignatura) }
                )
            }
        }
    }
}

@Composable
private fun AsignaturaCard(
    asignatura: AsignaturaEntity,
    puedeHabilitar: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onToggle: () -> Unit
) {
    // Animación: la tarjeta se "hunde" un poco al presionarla
    val interaccion = remember { MutableInteractionSource() }
    val presionada by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionada) 0.96f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "escalaAsignatura"
    )
    val opacidad by animateFloatAsState(if (asignatura.habilitada) 1f else 0.6f, label = "opacidadAsignatura")

    ElevatedCard(
        onClick = onClick,
        interactionSource = interaccion,
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = escala; scaleY = escala }
            .alpha(opacidad)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(asignatura.nombre, style = MaterialTheme.typography.titleMedium)
                    if (!asignatura.habilitada) {
                        EstadoChip(
                            "Deshabilitada",
                            MaterialTheme.colorScheme.errorContainer,
                            MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                    if (asignatura.pendiente) {
                        EstadoChip(
                            "Sin sincronizar",
                            MaterialTheme.colorScheme.secondaryContainer,
                            MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    asignatura.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (puedeHabilitar) {
                IconButton(onClick = onToggle) {
                    Icon(
                        if (asignatura.habilitada) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (asignatura.habilitada) "Deshabilitar" else "Habilitar",
                        tint = if (asignatura.habilitada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    )
                }
            } else {
<<<<<<< HEAD
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
=======
<<<<<<< HEAD
                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
=======
                Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
            }
        }
    }
}
<<<<<<< HEAD
=======
<<<<<<< HEAD
=======

>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
