package com.example.aplic_movil_didact.ui.screens

import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.di.AppViewModelProvider
import com.example.aplic_movil_didact.ui.components.BotonCargando
import com.example.aplic_movil_didact.ui.components.CampoTexto
import com.example.aplic_movil_didact.ui.components.EstadoChip
import com.example.aplic_movil_didact.ui.components.FotoMiniatura
import com.example.aplic_movil_didact.ui.components.NotaBadge
<<<<<<< HEAD
import com.example.aplic_movil_didact.ui.components.rememberTomarFoto
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.utils.formatoFecha
import com.example.aplic_movil_didact.viewmodels.TareaViewModel
=======
<<<<<<< HEAD
import com.example.aplic_movil_didact.ui.components.rememberTomarFoto
import com.example.aplic_movil_didact.ui.components.sacudir
import com.example.aplic_movil_didact.utils.formatoFecha
import com.example.aplic_movil_didact.viewmodels.TareaViewModel
=======
import com.example.aplic_movil_didact.utils.formatoFecha
import com.example.aplic_movil_didact.viewmodels.ContentViewModel
import com.example.aplic_movil_didact.viewmodels.SesionUsuario
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Envoltorio para distinguir "cargando" (null) de "no hay entrega" (Carga(null)). */
private data class CargaEntrega(val entrega: EntregaEntity?)
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

/**
 * Entrega de una tarea. Además de escribir, el estudiante puede:
 * - adjuntar un archivo (selector de documentos del sistema)
 * - sacar una foto del cuaderno con la CÁMARA (recurso nativo)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(
    tareaTitulo: String,
    asignatura: String,
    unidad: String,
    onVolver: () -> Unit,
    vm: TareaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
<<<<<<< HEAD
    LaunchedEffect(tareaTitulo, asignatura, unidad) { vm.cargar(tareaTitulo, asignatura, unidad) }
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
=======
<<<<<<< HEAD
    LaunchedEffect(tareaTitulo, asignatura, unidad) { vm.cargar(tareaTitulo, asignatura, unidad) }
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
=======
    var respuesta by rememberSaveable { mutableStateOf("") }
    var archivoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var nombreArchivo by rememberSaveable { mutableStateOf<String?>(null) }
    var enviando by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Punto 7: se consulta en la BD si este estudiante ya entregó esta tarea.
    // Así el bloqueo se mantiene aunque salga de la pantalla, cierre sesión o cierre la app.
    val carga by remember(sesion.email, asignatura, unidadTitulo, tareaTitle) {
        contentViewModel.getEntregaDeEstudiante(sesion.email, asignatura, unidadTitulo, tareaTitle)
            .map { CargaEntrega(it) }
    }.collectAsStateWithLifecycle(initialValue = null)

>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    val context = LocalContext.current

    LaunchedEffect(estado.mensaje, estado.mensajeError) {
        val mensaje = estado.mensajeError ?: estado.mensaje
        if (mensaje != null) {
            snackbar.showSnackbar(mensaje)
            vm.mensajeMostrado()
        }
    }

    // Selector de archivos del sistema (Storage Access Framework: no necesita permisos)
    val selectorArchivo = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            var nombre: String? = null
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val indice = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst() && indice >= 0) nombre = cursor.getString(indice)
            }
            vm.onArchivoSeleccionado(nombre ?: "archivo_adjunto")
        }
    }

    // Cámara: pide permiso si hace falta y guarda la foto en la carpeta privada de la app
    val tomarFoto = rememberTomarFoto(
        prefijo = "tarea",
        onFoto = vm::onFotoTomada,
        onPermiso = vm::onPermisoCamara
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(tareaTitulo) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { innerPadding ->
        // Transición entre cargando / formulario / ya entregada
        AnimatedContent(
            targetState = when {
                estado.cargando -> 0
                estado.entregaExistente == null -> 1
                else -> 2
            },
            transitionSpec = { (fadeIn() + slideInVertically(initialOffsetY = { 40 })) togetherWith fadeOut() },
            label = "estadoTarea",
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) { vista ->
            when (vista) {
                0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                2 -> estado.entregaExistente?.let { EntregaRealizada(it, onVolver) }
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                        .sacudir(estado.intentosFallidos),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small) {
                        Row(modifier = Modifier.padding(10.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text("${estado.asignatura} · ${estado.unidad}", style = MaterialTheme.typography.labelMedium)
                                Text("Entregando como: ${estado.estudianteNombre}", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                    Text(estado.descripcion, style = MaterialTheme.typography.bodyLarge)

                    CampoTexto(
                        valor = estado.respuesta,
                        onCambio = vm::onRespuestaChange,
                        etiqueta = "Tu respuesta",
                        icono = Icons.Filled.Edit,
                        error = estado.respuestaError,
                        ayuda = "Palabras: ${estado.palabras}",
                        placeholder = "Escribe tu respuesta aquí...",
                        lineas = 6
                    )

                    // Adjuntos: foto del cuaderno (cámara) o archivo
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Adjuntos", style = MaterialTheme.typography.titleSmall)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = tomarFoto, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (estado.fotoPath == null) "Foto del cuaderno" else "Otra foto")
                                }
                                OutlinedButton(onClick = { selectorArchivo.launch(arrayOf("*/*")) }, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Archivo")
                                }
                            }
                            AnimatedVisibility(visible = estado.permisoCamaraDenegado) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "Sin permiso de cámara. Puedes darlo en Ajustes del teléfono > Apps > MPAZ PRO.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            estado.fotoPath?.let { ruta ->
                                Box {
                                    FotoMiniatura(ruta, modifier = Modifier.fillMaxWidth().height(180.dp))
                                    IconButton(onClick = vm::quitarFoto, modifier = Modifier.align(Alignment.TopEnd)) {
                                        Icon(Icons.Filled.Close, contentDescription = "Quitar foto", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                            estado.nombreArchivo?.let { nombre ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(nombre, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                    IconButton(onClick = vm::quitarArchivo) {
                                        Icon(Icons.Filled.Close, contentDescription = "Quitar archivo")
                                    }
                                }
                            }
                        }
                    }

                    Text(
                        "Ojo: una vez entregada, la tarea no se puede volver a subir.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    BotonCargando(
                        texto = "Entregar tarea",
                        cargando = estado.enviando,
                        onClick = vm::entregar,
                        icono = Icons.AutoMirrored.Filled.Send,
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    )
<<<<<<< HEAD
=======
<<<<<<< HEAD
=======

                    Button(
                        interactionSource = btnInteraction,
                        onClick = {
                            // Activa la vibración háptica del dispositivo
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            enviando = true
                            contentViewModel.entregarTarea(
                                estudianteEmail = sesion.email,
                                estudianteNombre = sesion.nombre,
                                asignatura = asignatura,
                                unidadTitulo = unidadTitulo,
                                tareaTitle = tareaTitle,
                                respuestaTexto = respuesta,
                                nombreArchivo = nombreArchivo
                            ) { guardada ->
                                enviando = false
                                if (!guardada) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Esta tarea ya estaba entregada, no se puede volver a subir.")
                                    }
                                }
                                // Si se guardó, el Flow de la BD cambia solo a la vista "Tarea entregada"
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = btnScale
                                scaleY = btnScale
                            },
                        enabled = !enviando && (respuesta.isNotBlank() || archivoUri != null)
                    ) {
                        if (enviando) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Entregar tarea")
                        }
                    }
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                }
            }
        }
    }
}

/** Vista de solo lectura cuando la tarea ya fue entregada (no se puede volver a subir). */
@Composable
private fun EntregaRealizada(entrega: EntregaEntity, onVolver: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            if (entrega.pendiente) Icons.Filled.CloudUpload else Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(72.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Text(
            if (entrega.pendiente) "Tarea guardada en el teléfono" else "¡Tarea entregada!",
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            if (entrega.pendiente) "Se enviará sola apenas vuelva la conexión con el servidor."
            else "Entregada el ${formatoFecha(entrega.fechaEntrega)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (entrega.calificada && entrega.calificacion != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tu nota: ", style = MaterialTheme.typography.titleMedium)
                NotaBadge(entrega.calificacion, grande = true)
            }
            if (!entrega.observacion.isNullOrBlank()) {
                Text("Comentario del docente: ${entrega.observacion}", textAlign = TextAlign.Center)
            }
        } else {
            EstadoChip("En revisión por el docente", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
        }
        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Tu respuesta", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(entrega.respuestaTexto.ifBlank { "(sin texto)" }, style = MaterialTheme.typography.bodyMedium)
                entrega.fotoPath?.let { FotoMiniatura(it, modifier = Modifier.fillMaxWidth().height(180.dp)) }
                entrega.nombreArchivo?.let {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(it, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.small, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Esta tarea ya fue entregada y no se puede volver a subir.", style = MaterialTheme.typography.bodySmall)
            }
        }
        OutlinedButton(onClick = onVolver) { Text("Volver") }
    }
}
