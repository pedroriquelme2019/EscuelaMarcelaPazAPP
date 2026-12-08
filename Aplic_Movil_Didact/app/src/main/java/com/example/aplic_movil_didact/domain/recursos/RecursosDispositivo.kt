package com.example.aplic_movil_didact.domain.recursos

/**
 * Interfaces de los recursos nativos que usan los ViewModels.
 * La implementación real (Android) está en el paquete "device".
 * Así los ViewModels no dependen de Android y se pueden probar con objetos falsos.
 */
interface Notificador {
    /** true si en este teléfono se pueden mostrar notificaciones (Android 13+ pide permiso). */
    fun puedeNotificar(): Boolean

    fun notificar(titulo: String, mensaje: String)
}

interface Vibrador {
    /** Vibración corta doble: cuando un formulario tiene errores. */
    fun vibrarError()

    /** Vibración suave: cuando algo se guardó bien. */
    fun vibrarExito()
}

/** Implementaciones vacías por si algo no está disponible (y para previews). */
object NotificadorVacio : Notificador {
    override fun puedeNotificar(): Boolean = false
    override fun notificar(titulo: String, mensaje: String) = Unit
}

object VibradorVacio : Vibrador {
    override fun vibrarError() = Unit
    override fun vibrarExito() = Unit
}
