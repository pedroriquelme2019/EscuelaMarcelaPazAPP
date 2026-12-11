package com.example.aplic_movil_didact.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
<<<<<<< HEAD
import com.example.aplic_movil_didact.ui.theme.AzulNota
import com.example.aplic_movil_didact.ui.theme.RojoNota
import com.example.aplic_movil_didact.utils.Notas

fun colorNota(nota: Float): Color = if (Notas.estaAprobada(nota)) AzulNota else RojoNota
=======
<<<<<<< HEAD
import com.example.aplic_movil_didact.ui.theme.AzulNota
import com.example.aplic_movil_didact.ui.theme.RojoNota
import com.example.aplic_movil_didact.utils.Notas

fun colorNota(nota: Float): Color = if (Notas.estaAprobada(nota)) AzulNota else RojoNota
=======
import com.example.aplic_movil_didact.utils.Notas

private val AzulNota = Color(0xFF1565C0)
private val RojoNota = Color(0xFFC62828)

fun colorNota(nota: Float): Color = if (nota >= Notas.APROBACION) AzulNota else RojoNota
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

/** Nota con color: azul si aprueba, rojo si está bajo 4.0 (como en el libro de clases). */
@Composable
fun NotaBadge(nota: Float, modifier: Modifier = Modifier, grande: Boolean = false) {
    Surface(
        color = colorNota(nota),
        contentColor = Color.White,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = Notas.formato(nota),
            style = if (grande) MaterialTheme.typography.titleLarge else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(
                horizontal = if (grande) 16.dp else 10.dp,
                vertical = if (grande) 6.dp else 3.dp
            )
        )
    }
}

@Composable
fun EstadoChip(texto: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(color = container, contentColor = content, shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
        )
    }
}

<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
/** Botón con efecto rebote al presionarlo (animación funcional). */
@Composable
fun BotonRebote(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.92f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "botonRebote"
    )
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interaccion,
        modifier = modifier.graphicsLayer { scaleX = escala; scaleY = escala },
        content = content
    )
}

/** Botón principal que muestra una ruedita mientras carga. */
@Composable
fun BotonCargando(
    texto: String,
    cargando: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icono: ImageVector? = null,
    enabled: Boolean = true
) {
    val interaccion = remember { MutableInteractionSource() }
    val presionado by interaccion.collectIsPressedAsState()
    val escala by animateFloatAsState(
        targetValue = if (presionado) 0.95f else 1f,
        animationSpec = spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium),
        label = "botonCargando"
    )
    Button(
        onClick = onClick,
        enabled = enabled && !cargando,
        interactionSource = interaccion,
        modifier = modifier.graphicsLayer { scaleX = escala; scaleY = escala }
    ) {
        if (cargando) {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else {
            if (icono != null) {
                Icon(icono, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(texto)
        }
    }
}

/** Mensaje centrado para listas vacías. */
@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            icono,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
        Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            mensaje,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )
    }
}

/** Aviso de que los microservicios no responden (la app sigue con los datos de Room). */
@Composable
fun BannerSinConexion(modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                "Sin conexión con el servidor: estás viendo lo guardado en el teléfono",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}
<<<<<<< HEAD
=======
=======

>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30

@Composable
fun ConfirmarCerrarSesionDialog(onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) },
        title = { Text("Cerrar sesión") },
        text = { Text("¿Quieres cerrar sesión? Después puedes entrar con otra cuenta.") },
        confirmButton = { Button(onClick = onConfirmar) { Text("Cerrar sesión") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

/** Diálogo genérico de confirmación (para eliminar / devolver). */
@Composable
fun ConfirmarDialog(
    titulo: String,
    mensaje: String,
    textoConfirmar: String,
    icono: ImageVector,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancelar,
        icon = { Icon(icono, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
        title = { Text(titulo) },
        text = { Text(mensaje) },
        confirmButton = { Button(onClick = onConfirmar) { Text(textoConfirmar) } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
