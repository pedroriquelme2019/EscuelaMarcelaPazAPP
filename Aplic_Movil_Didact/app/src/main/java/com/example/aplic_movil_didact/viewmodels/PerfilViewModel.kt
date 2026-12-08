package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilUiState(
    val usuario: Usuario? = null,
    val nombre: String = "",
    val telefono: String = "",
    val fotoPath: String? = null,
    val nombreError: String? = null,
    val telefonoError: String? = null,
    val mostrarCambioPassword: Boolean = false,
    val passwordActual: String = "",
    val passwordNueva: String = "",
    val confirmacion: String = "",
    val passwordActualError: String? = null,
    val passwordNuevaError: String? = null,
    val confirmacionError: String? = null,
    val guardando: Boolean = false,
    val permisoCamaraDenegado: Boolean = false,
    val mensaje: String? = null,
    val mensajeError: String? = null,
    val intentosFallidos: Int = 0
) {
    val hayCambios: Boolean
        get() = usuario != null &&
            (nombre.trim() != usuario.nombre || telefono.trim() != usuario.telefono || fotoPath != usuario.fotoPath)
}

/** Modificación de perfil: nombre, teléfono, foto (cámara) y cambio de contraseña. */
class PerfilViewModel(
    private val sesion: SesionManager,
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    init {
        sesion.actual?.let { cargarDesde(it) }
    }

    private fun cargarDesde(usuario: Usuario) {
        _uiState.update {
            it.copy(usuario = usuario, nombre = usuario.nombre, telefono = usuario.telefono, fotoPath = usuario.fotoPath)
        }
    }

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null) }
    fun onTelefonoChange(v: String) = _uiState.update { it.copy(telefono = v, telefonoError = null) }

    /** La pantalla llama esto cuando la cámara devolvió la foto ya guardada en el teléfono. */
    fun onFotoTomada(path: String) = _uiState.update { it.copy(fotoPath = path, permisoCamaraDenegado = false) }
    fun quitarFoto() = _uiState.update { it.copy(fotoPath = null) }
    fun onPermisoCamara(concedido: Boolean) = _uiState.update { it.copy(permisoCamaraDenegado = !concedido) }

    fun guardar() {
        val s = _uiState.value
        if (s.guardando) return
        val nombreError = Validaciones.nombre.validar(s.nombre)
        val telefonoError = Validaciones.telefono.validar(s.telefono)
        if (nombreError != null || telefonoError != null) {
            vibrador.vibrarError()
            _uiState.update {
                it.copy(nombreError = nombreError, telefonoError = telefonoError, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }
        _uiState.update { it.copy(guardando = true, mensaje = null, mensajeError = null) }
        viewModelScope.launch {
            when (val r = usuarioRepository.actualizarPerfil(s.nombre, s.telefono, s.fotoPath)) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    cargarDesde(r.datos)
                    _uiState.update { it.copy(guardando = false, mensaje = r.mensaje ?: "Perfil actualizado") }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update { it.copy(guardando = false, mensajeError = r.mensaje) }
                }
            }
        }
    }

    fun toggleCambioPassword() = _uiState.update {
        it.copy(
            mostrarCambioPassword = !it.mostrarCambioPassword,
            passwordActual = "", passwordNueva = "", confirmacion = "",
            passwordActualError = null, passwordNuevaError = null, confirmacionError = null
        )
    }

    fun onPasswordActualChange(v: String) = _uiState.update { it.copy(passwordActual = v, passwordActualError = null) }
    fun onPasswordNuevaChange(v: String) = _uiState.update { it.copy(passwordNueva = v, passwordNuevaError = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }

    fun cambiarPassword() {
        val s = _uiState.value
        if (s.guardando) return
        val actualError = Validaciones.passwordLogin.validar(s.passwordActual)
        val nuevaError = Validaciones.passwordNueva.validar(s.passwordNueva)
            ?: if (s.passwordNueva == s.passwordActual) "La nueva contraseña debe ser distinta a la actual" else null
        val confirmacionError = Validaciones.confirmacion(s.passwordNueva).validar(s.confirmacion)
        if (actualError != null || nuevaError != null || confirmacionError != null) {
            vibrador.vibrarError()
            _uiState.update {
                it.copy(
                    passwordActualError = actualError,
                    passwordNuevaError = nuevaError,
                    confirmacionError = confirmacionError,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
            return
        }
        _uiState.update { it.copy(guardando = true, mensaje = null, mensajeError = null) }
        viewModelScope.launch {
            when (val r = usuarioRepository.cambiarPassword(s.passwordActual, s.passwordNueva)) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    _uiState.update {
                        it.copy(
                            guardando = false, mostrarCambioPassword = false,
                            passwordActual = "", passwordNueva = "", confirmacion = "",
                            mensaje = r.mensaje ?: "Contraseña cambiada"
                        )
                    }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update {
                        if (r.excepcion is AppException.CredencialesInvalidas || r.excepcion is AppException.DatosInvalidos) {
                            it.copy(guardando = false, passwordActualError = r.mensaje)
                        } else {
                            it.copy(guardando = false, mensajeError = r.mensaje)
                        }
                    }
                }
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null, mensajeError = null) }
}
