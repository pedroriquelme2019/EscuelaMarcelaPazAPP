package com.example.aplic_movil_didact.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/**
 * "Tiempo real": mientras la pantalla esté visible, ejecuta [onRefrescar] cada [intervaloMs].
 * Cuando la app pasa a segundo plano se detiene sola (no gasta batería ni datos).
 */
@Composable
fun AutoRefresco(intervaloMs: Long = 15_000L, onRefrescar: () -> Unit) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val accion by rememberUpdatedState(onRefrescar)
    LaunchedEffect(lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                accion()
                delay(intervaloMs)
            }
        }
    }
}
