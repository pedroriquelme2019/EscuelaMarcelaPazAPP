package com.example.aplic_movil_didact.testutil

import kotlinx.coroutines.flow.MutableStateFlow

/**
 * "Tabla" en memoria para los DAOs falsos. transaccion{} junta varios cambios
 * y los publica de una sola vez, igual que @Transaction en Room.
 */
class TablaFake<T>(inicial: List<T> = emptyList()) {
    val flujo = MutableStateFlow(inicial)
    private var copia: List<T>? = null

    var filas: List<T>
        get() = copia ?: flujo.value
        set(valor) {
            if (copia != null) copia = valor else flujo.value = valor
        }

    suspend fun transaccion(bloque: suspend () -> Unit) {
        copia = flujo.value
        try {
            bloque()
        } finally {
            val final = copia ?: flujo.value
            copia = null
            flujo.value = final
        }
    }
}
