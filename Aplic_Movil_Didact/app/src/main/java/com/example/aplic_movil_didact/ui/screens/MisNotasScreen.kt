package com.example.aplic_movil_didact.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChildCare
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.EstadoVacio
import com.example.aplic_movil_didact.ui.components.NotaBadge
<<<<<<< HEAD
import com.example.aplic_movil_didact.viewmodels.NotasViewModel
=======
<<<<<<< HEAD
import com.example.aplic_movil_didact.viewmodels.NotasViewModel
=======
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.viewmodels.ContentViewModel
import com.example.aplic_movil_didact.viewmodels.SesionUsuario
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

/**
 * "Mis notas" (estudiante) y "Mi pupilo" (apoderado): la misma pantalla,
 * el ViewModel decide de quién son las notas según el rol.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MisNotasScreen(
    onRefrescar: () -> Unit,
    vm: NotasViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(if (estado.esApoderado) "Mi pupilo" else "Mis notas")
                        if (estado.esApoderado && estado.estudianteNombre.isNotBlank()) {
                            Text(estado.estudianteNombre, style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                actions = { IconButton(onClick = onRefrescar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") } }
            )
        }
    ) { innerPadding ->
        when {
            estado.cargando -> Column(Modifier.fillMaxSize().padding(innerPadding), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator() }
            estado.sinPupilo -> Column(Modifier.fillMaxSize().padding(innerPadding), verticalArrangement = Arrangement.Center) {
                EstadoVacio(Icons.Filled.ChildCare, "No tienes un pupilo asociado",
                    "Pídele al administrador de la escuela que asocie a tu pupilo a tu cuenta")
            }
            estado.totalEntregas == 0 -> Column(Modifier.fillMaxSize().padding(innerPadding), verticalArrangement = Arrangement.Center) {
                EstadoVacio(
                    Icons.Filled.Grade,
                    if (estado.esApoderado) "Tu pupilo aún no tiene entregas" else "Todavía no tienes notas",
                    "Cuando se entreguen tareas y el docente las revise, aparecerán aquí"
                )
            }
            else -> LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize().padding(innerPadding)
            ) {
                item(key = "resumen") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Promedio general", style = MaterialTheme.typography.titleMedium)
                                Text("${estado.calificadas} calificadas · ${estado.enRevision} en revisión", style = MaterialTheme.typography.bodySmall)
                                if (estado.bajoCuatro > 0) {
                                    Text("${estado.bajoCuatro} nota(s) bajo 4.0", style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error)
                                }
                            }
                            val promedio = estado.promedioGeneral
                            if (promedio != null) NotaBadge(promedio, grande = true)
                            else Text("–", style = MaterialTheme.typography.headlineSmall)
                        }
                    }
                }
                estado.grupos.forEach { grupo ->
                    item(key = "asig_${grupo.asignatura}") {
                        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp).animateItem(), verticalAlignment = Alignment.CenterVertically) {
                            Text(grupo.asignatura, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                            grupo.promedio?.let {
                                Text("Prom. ", style = MaterialTheme.typography.labelSmall)
                                NotaBadge(it)
                            }
                        }
                    }
                    items(grupo.entregas, key = { it.id }) { entrega ->
                        NotaItem(entrega = entrega, modifier = Modifier.animateItem())
                    }
                }
            }
        }
    }
}

@Composable
private fun NotaItem(entrega: EntregaEntity, modifier: Modifier = Modifier) {
    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entrega.tareaTitle, style = MaterialTheme.typography.titleSmall)
                    Text(entrega.unidadTitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                when {
                    entrega.calificada && entrega.calificacion != null -> NotaBadge(entrega.calificacion)
                    entrega.pendiente -> EstadoChip("Por enviar", MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
                    else -> EstadoChip("En revisión", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                }
            }
            if (!entrega.observacion.isNullOrBlank()) {
                Text("Comentario del docente: ${entrega.observacion}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
