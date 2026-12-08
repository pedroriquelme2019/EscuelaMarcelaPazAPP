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

package com.example.aplic_movil_didact.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
<<<<<<< HEAD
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
=======
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

@Composable
fun CalendarioInstitucionalCard(
    feriados: List<FeriadoExternaDto>
) {
    var mesMostradoMillis by rememberSaveable {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
        )
    }
    val mesMostrado = remember(mesMostradoMillis) {
        Calendar.getInstance().apply { timeInMillis = mesMostradoMillis }
    }

    var diaSeleccionadoMillis by rememberSaveable {
        mutableStateOf(Calendar.getInstance().timeInMillis)
    }
    val diaSeleccionado = remember(diaSeleccionadoMillis) {
        Calendar.getInstance().apply { timeInMillis = diaSeleccionadoMillis }
    }

    val hoy = remember {
        claveFecha(Calendar.getInstance())
    }

    val nombreMes = remember(mesMostrado.timeInMillis) {
        SimpleDateFormat("MMMM yyyy", localeCL)
            .format(mesMostrado.time)
            .replaceFirstChar { it.uppercase() }
    }

    val fechasFeriados = remember(feriados) {
        feriados.mapNotNull { feriado ->
            parsearFecha(feriado.date)?.let {
                claveFecha(it)
            }
        }.toSet()
    }

    val primerDia = mesMostrado.clone() as Calendar
    primerDia.set(Calendar.DAY_OF_MONTH, 1)

    val diasMes = mesMostrado.getActualMaximum(Calendar.DAY_OF_MONTH)

    // El calendario comienza el lunes.
    val desplazamiento = (primerDia.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val diasCalendario = buildList<Calendar?> {
        repeat(desplazamiento) {
            add(null)
        }

        for (dia in 1..diasMes) {
            add(
                (primerDia.clone() as Calendar).apply {
                    set(Calendar.DAY_OF_MONTH, dia)
                }
            )
        }

        while (size < 42) {
            add(null)
        }
    }

    val feriadosSeleccionados = feriados.filter { feriado ->
        parsearFecha(feriado.date)?.let {
            claveFecha(it) == claveFecha(diaSeleccionado)
        } == true
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // Encabezado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Calendario institucional",
                    style = MaterialTheme.typography.titleMedium
                )

                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            // Navegación entre meses
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
                }

                Text(
                    nombreMes,
                    style = MaterialTheme.typography.titleMedium
                )

                IconButton(
                    onClick = {
                        val nuevo = mesMostrado.clone() as Calendar
                        nuevo.add(Calendar.MONTH, 1)
                        mesMostradoMillis = nuevo.timeInMillis
                    }
                ) {
                    Icon(
                        Icons.Default.ChevronRight,
                        contentDescription = "Mes siguiente"
                    )
                }
            }

            // Días de la semana
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "X", "J", "V", "S", "D")
                    .forEach { dia ->
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                dia,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
            }

            // Cuadrícula de días
            diasCalendario.chunked(7).forEach { semana ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    semana.forEach { fecha ->

                        if (fecha == null) {
                            Spacer(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                            )
                        } else {
                            val clave = claveFecha(fecha)
                            val esHoy = clave == hoy
                            val esSeleccionado =
                                clave == claveFecha(diaSeleccionado)
                            val esFeriado = clave in fechasFeriados

                            val fondo = when {
                                esSeleccionado ->
                                    MaterialTheme.colorScheme.primary

                                esHoy ->
                                    MaterialTheme.colorScheme.primaryContainer

                                esFeriado ->
                                    MaterialTheme.colorScheme.tertiaryContainer

                                else ->
                                    MaterialTheme.colorScheme.surface
                            }

                            val colorTexto = when {
                                esSeleccionado ->
                                    MaterialTheme.colorScheme.onPrimary

                                esHoy ->
                                    MaterialTheme.colorScheme.onPrimaryContainer

                                esFeriado ->
                                    MaterialTheme.colorScheme.onTertiaryContainer

                                else ->
                                    MaterialTheme.colorScheme.onSurface
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(44.dp)
                                    .clickable {
                                        diaSeleccionadoMillis = fecha.timeInMillis
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(fondo),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment =
                                            Alignment.CenterHorizontally,
                                        verticalArrangement =
                                            Arrangement.Center
                                    ) {
                                        Text(
                                            fecha.get(Calendar.DAY_OF_MONTH).toString(),
                                            color = colorTexto,
                                            fontSize = 13.sp
                                        )

                                        if (esFeriado && !esSeleccionado) {
                                            Box(
                                                modifier = Modifier
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        MaterialTheme.colorScheme.tertiary
                                                    )
                                            )
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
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
            }

            // Información del día seleccionado
            Text(
                text = SimpleDateFormat(
                    "EEEE d 'de' MMMM",
                    localeCL
                ).format(diaSeleccionado.time)
                    .replaceFirstChar { it.uppercase() },
                style = MaterialTheme.typography.titleSmall
            )

            if (feriadosSeleccionados.isNotEmpty()) {
                feriadosSeleccionados.forEach { feriado ->
                    Text(
                        text = "\u2022 ${feriado.title}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    val detalle = when {
                        feriado.extra.isNotBlank() -> feriado.extra
                        feriado.inalienable -> "Feriado irrenunciable"
                        feriado.type.isNotBlank() -> "Feriado ${feriado.type.lowercase(localeCL)}"
                        else -> ""
                    }
                    if (detalle.isNotBlank()) {
                        Text(
                            text = detalle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                Text(
                    "Sin feriados registrados para este día.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
