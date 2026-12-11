package com.example.aplic_movil_didact.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val EsquemaClaro = lightColorScheme(
    primary = AzulMarcela,
    onPrimary = Color.White,
    primaryContainer = AzulMarcelaClaro,
    onPrimaryContainer = AzulNoche,
    secondary = AmarilloLapiz,
    onSecondary = Tinta,
    secondaryContainer = AmarilloSuave,
    onSecondaryContainer = Color(0xFF3D2E00),
    tertiary = VerdePizarra,
    onTertiary = Color.White,
    tertiaryContainer = VerdeSuave,
    onTertiaryContainer = Color(0xFF0A3524),
    background = Papel,
    onBackground = Tinta,
    surface = Papel,
    onSurface = Tinta
)

private val EsquemaOscuro = darkColorScheme(
    primary = AzulMarcelaOscuro,
    onPrimary = AzulNoche,
    primaryContainer = Color(0xFF173B6B),
    onPrimaryContainer = AzulMarcelaClaro,
    secondary = AmarilloLapizOscuro,
    onSecondary = Color(0xFF3D2E00),
    secondaryContainer = Color(0xFF5C4600),
    onSecondaryContainer = AmarilloSuave,
    tertiary = VerdePizarraOscuro,
    onTertiary = Color(0xFF00382A),
    tertiaryContainer = Color(0xFF1B5E45),
    onTertiaryContainer = VerdeSuave,
    background = FondoOscuro,
    surface = FondoOscuro
)

/**
 * Tema propio del equipo. Se desactivó el "color dinámico" de Android 12+
 * para que la app SIEMPRE use los colores de la escuela (personalización visual).
 */
@Composable
fun MpazTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EsquemaOscuro else EsquemaClaro
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
