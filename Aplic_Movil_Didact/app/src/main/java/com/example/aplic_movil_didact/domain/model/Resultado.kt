package com.example.aplic_movil_didact.domain.model

import com.example.aplic_movil_didact.domain.error.AppException

/**
 * Resultado de una operación de los repositorios.
 * Clase sellada: o es Exito (con datos) o es Error (con la excepción).
 * El ViewModel hace un "when" y decide qué mostrar.
 */
sealed class Resultado<out T> {

    data class Exito<out T>(val datos: T, val mensaje: String? = null) : Resultado<T>()

    data class Error(val excepcion: AppException) : Resultado<Nothing>() {
        val mensaje: String get() = excepcion.message ?: "Error"
    }

    val esExito: Boolean get() = this is Exito

    fun datosOrNull(): T? = if (this is Exito) datos else null

    fun mensajeError(): String? = if (this is Error) mensaje else null
}
