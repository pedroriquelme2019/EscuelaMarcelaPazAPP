<<<<<<< HEAD
=======
<<<<<<< HEAD
package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
=======

>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
package com.example.aplic_movil_didact.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
<<<<<<< HEAD
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
=======
import androidx.compose.foundation.layout.*
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
<<<<<<< HEAD
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
=======
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
=======
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
<<<<<<< HEAD
import com.example.aplic_movil_didact.domain.model.Feriado
import com.example.aplic_movil_didact.utils.CalendarioUtils
=======
<<<<<<< HEAD
import com.example.aplic_movil_didact.domain.model.Feriado
import com.example.aplic_movil_didact.utils.CalendarioUtils

/**
 * Calendario con los feriados de Chile que vienen de la API externa (Boostr).
 * Toda la lógica de fechas está en CalendarioUtils; aquí solo se dibuja.
 */
@Composable
fun CalendarioInstitucionalCard(
    clavesFeriados: Set<String>,
    feriadosDe: (String) -> List<Feriado>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit
) {
    val ahora = remember { System.currentTimeMillis() }
    val claveHoy = remember { CalendarioUtils.claveDeMillis(ahora) }
    var mesMillis by rememberSaveable { mutableStateOf(CalendarioUtils.inicioDeMes(ahora)) }
    var diaSeleccionadoMillis by rememberSaveable { mutableStateOf(ahora) }
    val claveSeleccionada = CalendarioUtils.claveDeMillis(diaSeleccionadoMillis)

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calendario institucional", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (cargando) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            }

=======
import com.example.aplic_movil_didact.data.remote.dto.FeriadoExternaDto
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val localeCL = Locale("es", "CL")

private fun parsearFecha(fecha: String): Calendar? {
    val formatos = listOf(
        "yyyy-MM-dd",
        "dd-MM-yyyy",
        "dd/MM/yyyy"
    )

    for (formato in formatos) {
        try {
            val parser = SimpleDateFormat(formato, localeCL)
            parser.isLenient = false

            val fechaParseada = parser.parse(fecha) ?: continue

            return Calendar.getInstance().apply {
                time = fechaParseada
            }
        } catch (_: Exception) {
            // Intentar el siguiente formato
        }
    }

    return null
}

private fun claveFecha(fecha: Calendar): String {
    return SimpleDateFormat("yyyy-MM-dd", localeCL)
        .format(fecha.time)
}
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

/**
 * Calendario con los feriados de Chile que vienen de la API externa (Boostr).
 * Toda la lógica de fechas está en CalendarioUtils; aquí solo se dibuja.
 */
@Composable
fun CalendarioInstitucionalCard(
    clavesFeriados: Set<String>,
    feriadosDe: (String) -> List<Feriado>,
    cargando: Boolean,
    error: String?,
    onReintentar: () -> Unit
) {
    val ahora = remember { System.currentTimeMillis() }
    val claveHoy = remember { CalendarioUtils.claveDeMillis(ahora) }
    var mesMillis by rememberSaveable { mutableStateOf(CalendarioUtils.inicioDeMes(ahora)) }
    var diaSeleccionadoMillis by rememberSaveable { mutableStateOf(ahora) }
    val claveSeleccionada = CalendarioUtils.claveDeMillis(diaSeleccionadoMillis)

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Calendario institucional", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (cargando) CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            }

<<<<<<< HEAD
=======
            // Navegación entre meses
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
<<<<<<< HEAD
                IconButton(onClick = { mesMillis = CalendarioUtils.sumarMeses(mesMillis, -1) }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Mes anterior")
=======
<<<<<<< HEAD
                IconButton(onClick = { mesMillis = CalendarioUtils.sumarMeses(mesMillis, -1) }) {
                    Icon(Icons.Filled.ChevronLeft, contentDescription = "Mes anterior")
                }
                Text(CalendarioUtils.nombreMes(mesMillis), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { mesMillis = CalendarioUtils.sumarMeses(mesMillis, 1) }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Mes siguiente")
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach { dia ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(dia, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Animación: el mes nuevo entra deslizándose hacia el lado que se avanzó
            AnimatedContent(
                targetState = mesMillis,
                transitionSpec = {
                    val avanza = targetState > initialState
                    (slideInHorizontally { if (avanza) it else -it } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (avanza) -it else it } + fadeOut())
                },
                label = "mesCalendario"
            ) { mes ->
                val celdas = CalendarioUtils.construirMes(mes, claveHoy, clavesFeriados)
                Column {
                    celdas.chunked(7).forEach { semana ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            semana.forEach { celda ->
                                if (celda == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(42.dp))
                                } else {
                                    val seleccionado = celda.clave == claveSeleccionada
                                    val fondo = when {
                                        seleccionado -> MaterialTheme.colorScheme.primary
                                        celda.esHoy -> MaterialTheme.colorScheme.primaryContainer
                                        celda.esFeriado -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    val colorTexto = when {
                                        seleccionado -> MaterialTheme.colorScheme.onPrimary
                                        celda.esHoy -> MaterialTheme.colorScheme.onPrimaryContainer
                                        celda.esFeriado -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clickable { diaSeleccionadoMillis = celda.millis },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier.size(38.dp).clip(CircleShape).background(fondo),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(celda.dia.toString(), color = colorTexto, fontSize = 13.sp)
                                                if (celda.esFeriado && !seleccionado) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.secondary)
                                                    )
                                                }
                                            }
=======
                IconButton(
                    onClick = {
                        val nuevo = mesMostrado.clone() as Calendar
                        nuevo.add(Calendar.MONTH, -1)
                        mesMostradoMillis = nuevo.timeInMillis
                    }
                ) {
                    Icon(
                        Icons.Default.ChevronLeft,
                        contentDescription = "Mes anterior"
                    )
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                }
                Text(CalendarioUtils.nombreMes(mesMillis), style = MaterialTheme.typography.titleMedium)
                IconButton(onClick = { mesMillis = CalendarioUtils.sumarMeses(mesMillis, 1) }) {
                    Icon(Icons.Filled.ChevronRight, contentDescription = "Mes siguiente")
                }
            }

            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach { dia ->
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text(dia, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // Animación: el mes nuevo entra deslizándose hacia el lado que se avanzó
            AnimatedContent(
                targetState = mesMillis,
                transitionSpec = {
                    val avanza = targetState > initialState
                    (slideInHorizontally { if (avanza) it else -it } + fadeIn()) togetherWith
                        (slideOutHorizontally { if (avanza) -it else it } + fadeOut())
                },
                label = "mesCalendario"
            ) { mes ->
                val celdas = CalendarioUtils.construirMes(mes, claveHoy, clavesFeriados)
                Column {
                    celdas.chunked(7).forEach { semana ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            semana.forEach { celda ->
                                if (celda == null) {
                                    Spacer(modifier = Modifier.weight(1f).height(42.dp))
                                } else {
                                    val seleccionado = celda.clave == claveSeleccionada
                                    val fondo = when {
                                        seleccionado -> MaterialTheme.colorScheme.primary
                                        celda.esHoy -> MaterialTheme.colorScheme.primaryContainer
                                        celda.esFeriado -> MaterialTheme.colorScheme.secondaryContainer
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    val colorTexto = when {
                                        seleccionado -> MaterialTheme.colorScheme.onPrimary
                                        celda.esHoy -> MaterialTheme.colorScheme.onPrimaryContainer
                                        celda.esFeriado -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onSurface
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(42.dp)
                                            .clickable { diaSeleccionadoMillis = celda.millis },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier.size(38.dp).clip(CircleShape).background(fondo),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(celda.dia.toString(), color = colorTexto, fontSize = 13.sp)
                                                if (celda.esFeriado && !seleccionado) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(4.dp)
                                                            .clip(CircleShape)
                                                            .background(MaterialTheme.colorScheme.secondary)
                                                    )
<<<<<<< HEAD
                                                }
                                            }
=======
                                            )
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

<<<<<<< HEAD
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Referencia("Hoy", MaterialTheme.colorScheme.primaryContainer)
                Referencia("Feriado", MaterialTheme.colorScheme.secondaryContainer)
=======
<<<<<<< HEAD
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Referencia("Hoy", MaterialTheme.colorScheme.primaryContainer)
                Referencia("Feriado", MaterialTheme.colorScheme.secondaryContainer)
            }

            Text(CalendarioUtils.nombreDia(diaSeleccionadoMillis), style = MaterialTheme.typography.titleSmall)
            val feriadosDelDia = feriadosDe(claveSeleccionada)
            when {
                error != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
                feriadosDelDia.isEmpty() -> Text(
                    "Sin feriados para este día.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> feriadosDelDia.forEach { feriado ->
                    Text("• ${feriado.titulo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    if (feriado.detalle.isNotBlank()) {
                        Text(feriado.detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(
                "Fuente: API pública de feriados de Chile (api.boostr.cl)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun Referencia(texto: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall)
    }
}
=======
            // Referencias
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Hoy", style = MaterialTheme.typography.labelSmall)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text("Feriado", style = MaterialTheme.typography.labelSmall)
                }
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
            }

            Text(CalendarioUtils.nombreDia(diaSeleccionadoMillis), style = MaterialTheme.typography.titleSmall)
            val feriadosDelDia = feriadosDe(claveSeleccionada)
            when {
                error != null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        error,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onReintentar) { Text("Reintentar") }
                }
                feriadosDelDia.isEmpty() -> Text(
                    "Sin feriados para este día.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                else -> feriadosDelDia.forEach { feriado ->
                    Text("• ${feriado.titulo}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    if (feriado.detalle.isNotBlank()) {
                        Text(feriado.detalle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(
                "Fuente: API pública de feriados de Chile (api.boostr.cl)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}
<<<<<<< HEAD

@Composable
private fun Referencia(texto: String, color: androidx.compose.ui.graphics.Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(modifier = Modifier.width(5.dp))
        Text(texto, style = MaterialTheme.typography.labelSmall)
    }
}
=======
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
