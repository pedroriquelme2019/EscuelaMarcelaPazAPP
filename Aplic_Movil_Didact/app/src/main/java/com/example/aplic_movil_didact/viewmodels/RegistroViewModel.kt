package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegistroUiState(
    val nombre: String = "",
    val email: String = "",
    val telefono: String = "",
    val emailPupilo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,
    val aceptaTerminos: Boolean = false,
    val nombreError: String? = null,
    val emailError: String? = null,
    val telefonoError: String? = null,
    val emailPupiloError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val terminosError: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val intentosFallidos: Int = 0,
    /** Evento: correo recién registrado (la pantalla vuelve al login con él). */
    val registrado: String? = null
) {
    val rolDetectado: Rol? get() = Rol.desdeCorreo(email)
    val esApoderado: Boolean get() = rolDetectado == Rol.Apoderado
}

class RegistroViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState: StateFlow<RegistroUiState> = _uiState.asStateFlow()

    fun onNombreChange(v: String) = _uiState.update { it.copy(nombre = v, nombreError = null) }
    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onTelefonoChange(v: String) = _uiState.update { it.copy(telefono = v, telefonoError = null) }
    fun onEmailPupiloChange(v: String) = _uiState.update { it.copy(emailPupilo = v, emailPupiloError = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }
    fun togglePasswordVisible() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    fun onTerminosChange(v: Boolean) = _uiState.update { it.copy(aceptaTerminos = v, terminosError = null) }

    /** Valida todos los campos a la vez (así el usuario ve todos los errores juntos). */
    fun validar(): Boolean {
        val s = _uiState.value
        val errores = s.copy(
            nombreError = Validaciones.nombre.validar(s.nombre),
            emailError = Validaciones.emailRegistro.validar(s.email),
            telefonoError = Validaciones.telefono.validar(s.telefono),
            emailPupiloError = if (s.esApoderado) Validaciones.emailPupilo.validar(s.emailPupilo) else null,
            passwordError = Validaciones.passwordNueva.validar(s.password),
            confirmacionError = Validaciones.confirmacion(s.password).validar(s.confirmacion),
            terminosError = if (s.aceptaTerminos) null else "Debes aceptar el uso de tus datos para crear la cuenta"
        )
        val valido = listOf(
            errores.nombreError, errores.emailError, errores.telefonoError, errores.emailPupiloError,
            errores.passwordError, errores.confirmacionError, errores.terminosError
        ).all { it == null }
        _uiState.value = if (valido) errores else errores.copy(intentosFallidos = s.intentosFallidos + 1)
        return valido
    }

    fun registrar() {
        if (_uiState.value.cargando) return
        if (!validar()) {
            vibrador.vibrarError()
            return
        }
        val s = _uiState.value
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            val resultado = usuarioRepository.registrar(
                nombre = s.nombre,
                email = s.email,
                password = s.password,
                telefono = s.telefono,
                emailPupilo = if (s.esApoderado) s.emailPupilo else ""
            )
            when (resultado) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    _uiState.update { it.copy(cargando = false, registrado = resultado.datos.email) }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update {
                        val base = it.copy(cargando = false, intentosFallidos = it.intentosFallidos + 1)
                        when (resultado.excepcion) {
                            is AppException.Conflicto -> base.copy(emailError = resultado.mensaje)
                            else -> base.copy(mensajeError = resultado.mensaje)
                        }
                    }
                }
            }
        }
    }

    fun navegacionConsumida() = _uiState.update { it.copy(registrado = null) }

    fun mensajeMostrado() = _uiState.update { it.copy(mensajeError = null) }
}
