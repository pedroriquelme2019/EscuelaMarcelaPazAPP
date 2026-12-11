package com.example.aplic_movil_didact.data.session

import com.example.aplic_movil_didact.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Guarda quién inició sesión. Es un solo objeto para toda la app (lo crea el AppContainer)
 * y los ViewModels lo observan para saber el usuario y su rol.
 */
class SesionManager {
    private val _usuario = MutableStateFlow<Usuario?>(null)
    val usuario: StateFlow<Usuario?> = _usuario.asStateFlow()

    val actual: Usuario? get() = _usuario.value

    fun haySesion(): Boolean = _usuario.value != null

    fun iniciar(usuario: Usuario) {
        _usuario.value = usuario
    }

    /** Se usa cuando el usuario edita su perfil (solo si es el mismo que está logueado). */
    fun actualizar(usuario: Usuario) {
        if (_usuario.value?.email == usuario.email) _usuario.value = usuario
    }

    fun cerrar() {
        _usuario.value = null
    }
}
