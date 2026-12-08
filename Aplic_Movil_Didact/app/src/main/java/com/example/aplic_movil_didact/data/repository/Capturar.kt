package com.example.aplic_movil_didact.data.repository

import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado

const val MENSAJE_PENDIENTE = "Guardado sin conexión. Se enviará al servidor cuando vuelva la conexión."

/** Ejecuta el bloque y convierte una AppException en Resultado.Error. */
internal inline fun <T> capturar(mensajeExito: String? = null, bloque: () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque(), mensajeExito)
    } catch (e: AppException) {
        Resultado.Error(e)
    }
