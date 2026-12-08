package com.example.aplic_movil_didact.testutil

import com.example.aplic_movil_didact.domain.recursos.Notificador
import com.example.aplic_movil_didact.domain.recursos.Vibrador

class FakeNotificador(var permitido: Boolean = true) : Notificador {
    val enviadas = mutableListOf<Pair<String, String>>()
    override fun puedeNotificar(): Boolean = permitido
    override fun notificar(titulo: String, mensaje: String) {
        enviadas.add(titulo to mensaje)
    }
}

class FakeVibrador : Vibrador {
    var errores = 0
    var exitos = 0
    override fun vibrarError() {
        errores++
    }
    override fun vibrarExito() {
        exitos++
    }
}
