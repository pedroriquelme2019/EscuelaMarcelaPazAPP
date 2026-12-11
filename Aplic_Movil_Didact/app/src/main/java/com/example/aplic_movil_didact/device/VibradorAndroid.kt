package com.example.aplic_movil_didact.device

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.aplic_movil_didact.domain.recursos.Vibrador

/**
 * RECURSO NATIVO 3: motor de vibración (permiso VIBRATE en el manifest).
 * Patrón doble para errores de formulario y uno corto cuando algo sale bien.
 */
class VibradorAndroid(context: Context) : Vibrador {

    private val vibrator: Vibrator? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            manager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }

    override fun vibrarError() = vibrar(longArrayOf(0, 70, 60, 70))

    override fun vibrarExito() = vibrar(longArrayOf(0, 40))

    private fun vibrar(patron: LongArray) {
        val v = vibrator ?: return
        if (!v.hasVibrator()) return
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                v.vibrate(VibrationEffect.createWaveform(patron, -1))
            } else {
                @Suppress("DEPRECATION")
                v.vibrate(patron, -1)
            }
        } catch (e: SecurityException) {
            // sin permiso de vibración: no pasa nada, la app sigue funcionando
        }
    }
}
