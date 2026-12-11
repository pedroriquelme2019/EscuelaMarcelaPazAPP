package com.example.aplic_movil_didact.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Campo de texto de TODOS los formularios: ícono a la izquierda, ícono de error a la
 * derecha y mensaje bajo el campo. El mensaje de error llega desde el ViewModel
 * (la pantalla no valida nada, solo muestra).
 */
@Composable
fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: ImageVector,
    modifier: Modifier = Modifier,
    error: String? = null,
    ayuda: String? = null,
    placeholder: String? = null,
    esPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onTogglePassword: (() -> Unit)? = null,
    teclado: KeyboardType = KeyboardType.Text,
    accionTeclado: ImeAction = ImeAction.Next,
    onAccion: (() -> Unit)? = null,
    capitalizacion: KeyboardCapitalization = KeyboardCapitalization.None,
    habilitado: Boolean = true,
    lineas: Int = 1
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        placeholder = if (placeholder != null) ({ Text(placeholder) }) else null,
        leadingIcon = { Icon(icono, contentDescription = null) },
        trailingIcon = {
            if (esPassword && onTogglePassword != null) {
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                        contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña",
                        tint = if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else if (error != null) {
                Icon(Icons.Filled.Error, contentDescription = "Campo con error", tint = MaterialTheme.colorScheme.error)
            }
        },
        supportingText = {
            if (error != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.ErrorOutline, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(error)
                }
            } else if (ayuda != null) {
                Text(ayuda)
            }
        },
        isError = error != null,
        visualTransformation = if (esPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            capitalization = capitalizacion,
            keyboardType = teclado,
            imeAction = accionTeclado
        ),
        keyboardActions = if (onAccion != null) KeyboardActions(onDone = { onAccion() }) else KeyboardActions.Default,
        singleLine = lineas == 1,
        minLines = lineas,
        enabled = habilitado,
        modifier = modifier.fillMaxWidth()
    )
}

/**
 * Animación de "sacudir" el formulario cuando hay errores (como cuando una clave está mala).
 * Se dispara cada vez que cambia [disparador] (el ViewModel lo sube en cada intento fallido).
 */
fun Modifier.sacudir(disparador: Int): Modifier = composed {
    val desplazamiento = remember { Animatable(0f) }
    val inicial = remember { disparador }
    LaunchedEffect(disparador) {
        if (disparador != inicial) {
            for (x in listOf(-18f, 18f, -12f, 12f, -6f, 6f, 0f)) {
                desplazamiento.animateTo(x, tween(durationMillis = 40))
            }
        }
    }
    offset { IntOffset(desplazamiento.value.roundToInt(), 0) }
}
