package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val rolDetectado: Rol? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val mensajeError: String? = null,
    val cargando: Boolean = false,
    /** Cada vez que el formulario falla sube en 1: la pantalla lo usa para la animación de "sacudir". */
    val intentosFallidos: Int = 0,
    /** Evento: cuando no es null, la pantalla navega al inicio. */
    val usuarioLogueado: Usuario? = null
)

class LoginViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(valor: String) {
        // El rol se detecta solo con el dominio del correo (no se elige)
        _uiState.update { it.copy(email = valor, emailError = null, rolDetectado = Rol.desdeCorreo(valor)) }
    }

    fun onPasswordChange(valor: String) {
        _uiState.update { it.copy(password = valor, passwordError = null) }
    }

    fun togglePasswordVisible() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    /** Después de registrarse o recuperar la contraseña se deja el correo escrito. */
    fun precargarEmail(email: String) {
        if (email.isNotBlank()) onEmailChange(email)
    }

    fun login() {
        val estado = _uiState.value
        if (estado.cargando) return

        val emailError = Validaciones.email.validar(estado.email)
        val passwordError = Validaciones.passwordLogin.validar(estado.password)
        if (emailError != null || passwordError != null) {
            vibrador.vibrarError()
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }

        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            when (val resultado = usuarioRepository.login(estado.email, estado.password)) {
                is Resultado.Exito -> _uiState.update {
                    it.copy(cargando = false, password = "", usuarioLogueado = resultado.datos)
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update { conError(it, resultado.excepcion) }
                }
            }
        }
    }

    private fun conError(estado: LoginUiState, e: AppException): LoginUiState {
        val base = estado.copy(cargando = false, intentosFallidos = estado.intentosFallidos + 1)
        return when (e) {
            is AppException.CredencialesInvalidas -> base.copy(passwordError = e.message)
            is AppException.SinPermiso, is AppException.DatosInvalidos -> base.copy(emailError = e.message)
            else -> base.copy(mensajeError = e.message)
        }
    }

    /** Se llama después de navegar, para que no vuelva a disparar la navegación. */
    fun navegacionConsumida() {
        _uiState.update { it.copy(usuarioLogueado = null) }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensajeError = null) }
    }

    /** Cerrar sesión: deja el formulario limpio para entrar con otra cuenta. */
    fun limpiar() {
        _uiState.value = LoginUiState()
    }
}
