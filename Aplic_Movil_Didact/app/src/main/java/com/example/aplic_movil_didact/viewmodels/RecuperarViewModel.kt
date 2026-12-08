package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.domain.recursos.Notificador
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PasoRecuperacion { SOLICITAR, RESTABLECER, LISTO }

data class RecuperarUiState(
    val paso: PasoRecuperacion = PasoRecuperacion.SOLICITAR,
    val email: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val codigoError: String? = null,
    val passwordError: String? = null,
    val confirmacionError: String? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null,
    val mensajeInfo: String? = null,
    /** Si el usuario no dio permiso de notificaciones, el código se muestra en pantalla. */
    val codigoEnPantalla: String? = null,
    val intentosFallidos: Int = 0
)

/**
 * Recuperar contraseña en 2 pasos:
 * 1) se pide un código al microservicio y llega como NOTIFICACIÓN (recurso nativo, simula el correo).
 * 2) se escribe el código + la nueva contraseña.
 */
class RecuperarViewModel(
    private val usuarioRepository: UsuarioRepository,
    private val notificador: Notificador,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecuperarUiState())
    val uiState: StateFlow<RecuperarUiState> = _uiState.asStateFlow()

    fun onEmailChange(v: String) = _uiState.update { it.copy(email = v, emailError = null) }
    fun onCodigoChange(v: String) = _uiState.update { it.copy(codigo = v.filter { c -> c.isDigit() }.take(6), codigoError = null) }
    fun onPasswordChange(v: String) = _uiState.update { it.copy(password = v, passwordError = null) }
    fun onConfirmacionChange(v: String) = _uiState.update { it.copy(confirmacion = v, confirmacionError = null) }
    fun togglePasswordVisible() = _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }

    fun precargarEmail(email: String) {
        if (email.isNotBlank() && _uiState.value.email.isBlank()) onEmailChange(email)
    }

    fun solicitarCodigo() {
        val s = _uiState.value
        if (s.cargando) return
        val error = Validaciones.email.validar(s.email)
        if (error != null) {
            vibrador.vibrarError()
            _uiState.update { it.copy(emailError = error, intentosFallidos = it.intentosFallidos + 1) }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            when (val r = usuarioRepository.solicitarCodigo(s.email)) {
                is Resultado.Exito -> {
                    val codigo = r.datos
                    val porNotificacion = notificador.puedeNotificar()
                    if (porNotificacion) {
                        notificador.notificar(
                            "Código para recuperar tu contraseña",
                            "Tu código de MPAZ PRO es $codigo. Vence en 10 minutos."
                        )
                    }
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            paso = PasoRecuperacion.RESTABLECER,
                            codigoEnPantalla = if (porNotificacion) null else codigo,
                            mensajeInfo = if (porNotificacion) "Te enviamos un código en una notificación"
                            else "No diste permiso de notificaciones, así que te mostramos el código aquí"
                        )
                    }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update {
                        val base = it.copy(cargando = false, intentosFallidos = it.intentosFallidos + 1)
                        if (r.excepcion is AppException.NoEncontrado) base.copy(emailError = r.mensaje)
                        else base.copy(mensajeError = r.mensaje)
                    }
                }
            }
        }
    }

    fun restablecer() {
        val s = _uiState.value
        if (s.cargando) return
        val codigoError = Validaciones.codigo.validar(s.codigo)
        val passwordError = Validaciones.passwordNueva.validar(s.password)
        val confirmacionError = Validaciones.confirmacion(s.password).validar(s.confirmacion)
        if (codigoError != null || passwordError != null || confirmacionError != null) {
            vibrador.vibrarError()
            _uiState.update {
                it.copy(
                    codigoError = codigoError,
                    passwordError = passwordError,
                    confirmacionError = confirmacionError,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
            return
        }
        _uiState.update { it.copy(cargando = true, mensajeError = null) }
        viewModelScope.launch {
            when (val r = usuarioRepository.restablecerPassword(s.email, s.codigo, s.password)) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    _uiState.update {
                        it.copy(cargando = false, paso = PasoRecuperacion.LISTO, mensajeInfo = r.mensaje, codigoEnPantalla = null)
                    }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update {
                        val base = it.copy(cargando = false, intentosFallidos = it.intentosFallidos + 1)
                        if (r.excepcion is AppException.DatosInvalidos) base.copy(codigoError = r.mensaje)
                        else base.copy(mensajeError = r.mensaje)
                    }
                }
            }
        }
    }

    fun volverAPedirCodigo() = _uiState.update {
        it.copy(paso = PasoRecuperacion.SOLICITAR, codigo = "", codigoError = null, codigoEnPantalla = null)
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensajeError = null, mensajeInfo = null) }
}
