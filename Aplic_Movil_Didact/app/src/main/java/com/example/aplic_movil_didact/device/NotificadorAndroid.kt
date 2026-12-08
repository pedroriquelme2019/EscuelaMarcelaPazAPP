package com.example.aplic_movil_didact.device

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.aplic_movil_didact.MainActivity
import com.example.aplic_movil_didact.R
import com.example.aplic_movil_didact.domain.recursos.Notificador

/**
 * RECURSO NATIVO 2: notificaciones locales.
 * - Android 13+ pide el permiso POST_NOTIFICATIONS en tiempo de ejecución (se pide en la UI).
 * - Antes de notificar se revisa el permiso (nunca se asume).
 * - El PendingIntent es IMMUTABLE (requisito de seguridad desde Android 12).
 */
class NotificadorAndroid(private val context: Context) : Notificador {

    fun crearCanal() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                "Avisos de MPAZ PRO",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Códigos para recuperar la contraseña, comprobantes de entrega y notas nuevas"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(canal)
        }
    }

    override fun puedeNotificar(): Boolean {
        val permiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        return permiso && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission") // el permiso se revisa en puedeNotificar()
    override fun notificar(titulo: String, mensaje: String) {
        if (!puedeNotificar()) return
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val alTocar = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setStyle(NotificationCompat.BigTextStyle().bigText(mensaje))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(alTocar)
            .build()
        NotificationManagerCompat.from(context).notify(siguienteId++, notificacion)
    }

    companion object {
        const val CANAL_ID = "mpaz_avisos"
        private var siguienteId = 1000
    }
}
