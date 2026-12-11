package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.CURSO_POR_DEFECTO
import com.example.aplic_movil_didact.domain.model.DatosUsuario
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.validacion.EsDeRol
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormUsuario(
    /** null = usuario nuevo; si tiene valor, es el correo del usuario que se está editando. */
    val emailOriginal: String? = null,
    val nombre: String = "",
    val email: String = "",
    val rol: Rol = Rol.Estudiante,
    val telefono: String = "",
    val curso: String = CURSO_POR_DEFECTO,
    val emailPupilo: String = "",
    val password: String = "",
    val nombreError: String? = null,
    val emailError: String? = null,
    val telefonoError: String? = null,
    val cursoError: String? = null,
    val emailPupiloError: String? = null,
    val passwordError: String? = null
) {
    val esNuevo: Boolean get() = emailOriginal == null
    val necesitaCurso: Boolean get() = rol == Rol.Estudiante || rol == Rol.Docente
    val necesitaPupilo: Boolean get() = rol == Rol.Apoderado
}

data class AdminUiState(
    val usuarios: List<UsuarioEntity> = emptyList(),
    val filtroRol: Rol? = null,
    val busqueda: String = "",
    val form: FormUsuario? = null,
    val usuarioAEliminar: UsuarioEntity? = null,
    val guardando: Boolean = false,
    val cargando: Boolean = true,
    val mensaje: String? = null,
    val emailPropio: String = ""
) {
    val visibles: List<UsuarioEntity> get() = AdminUsuariosViewModel.filtrar(usuarios, filtroRol, busqueda)
    fun cantidad(rol: Rol): Int = usuarios.count { it.rol == rol.nombre }
}

/** CRUD de usuarios del rol Administrador, contra el microservicio ms-usuarios. */
class AdminUsuariosViewModel(
    sesion: SesionManager,
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(AdminUiState(emailPropio = sesion.actual?.email.orEmpty()))
    val uiState: StateFlow<AdminUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            usuarioRepository.observarUsuarios().collect { lista ->
                _uiState.update { it.copy(usuarios = lista, cargando = false) }
            }
        }
    }

    fun cambiarFiltro(rol: Rol?) = _uiState.update { it.copy(filtroRol = rol) }
    fun onBusquedaChange(v: String) = _uiState.update { it.copy(busqueda = v) }

    fun abrirNuevo() = _uiState.update { it.copy(form = FormUsuario()) }

    fun abrirEdicion(u: UsuarioEntity) = _uiState.update {
        it.copy(
            form = FormUsuario(
                emailOriginal = u.email,
                nombre = u.nombre,
                email = u.email,
                rol = Rol.desdeNombre(u.rol) ?: Rol.Estudiante,
                telefono = u.telefono,
                curso = u.curso,
                emailPupilo = u.emailPupilo
            )
        )
    }

    fun cerrarForm() = _uiState.update { it.copy(form = null) }

    private fun editarForm(cambio: (FormUsuario) -> FormUsuario) =
        _uiState.update { s -> s.form?.let { s.copy(form = cambio(it)) } ?: s }

    fun onNombreChange(v: String) = editarForm { it.copy(nombre = v, nombreError = null) }
    fun onEmailChange(v: String) = editarForm { it.copy(email = v, emailError = null) }
    fun onRolChange(rol: Rol) = editarForm { it.copy(rol = rol, emailError = null, cursoError = null, emailPupiloError = null) }
    fun onTelefonoChange(v: String) = editarForm { it.copy(telefono = v, telefonoError = null) }
    fun onCursoChange(v: String) = editarForm { it.copy(curso = v, cursoError = null) }
    fun onEmailPupiloChange(v: String) = editarForm { it.copy(emailPupilo = v, emailPupiloError = null) }
    fun onPasswordChange(v: String) = editarForm { it.copy(password = v, passwordError = null) }

    fun validarForm(form: FormUsuario): FormUsuario {
        val reglaRol = EsDeRol(form.rol, "Para ${form.rol.nombre} el correo debe terminar en ${form.rol.dominio}")
        return form.copy(
            nombreError = Validaciones.nombre.validar(form.nombre),
            emailError = Validaciones.email.validar(form.email) ?: reglaRol.validar(form.email),
            telefonoError = Validaciones.telefono.validar(form.telefono),
            cursoError = if (form.necesitaCurso) Validaciones.curso.validar(form.curso) else null,
            emailPupiloError = if (form.necesitaPupilo) Validaciones.emailPupilo.validar(form.emailPupilo) else null,
            passwordError = if (form.esNuevo || form.password.isNotBlank()) Validaciones.passwordNueva.validar(form.password) else null
        )
    }

    fun guardar() {
        val s = _uiState.value
        val form = s.form ?: return
        if (s.guardando) return
        val validado = validarForm(form)
        val hayErrores = listOf(
            validado.nombreError, validado.emailError, validado.telefonoError,
            validado.cursoError, validado.emailPupiloError, validado.passwordError
        ).any { it != null }
        if (hayErrores) {
            vibrador.vibrarError()
            _uiState.update { it.copy(form = validado) }
            return
        }
        val datos = DatosUsuario(
            nombre = form.nombre,
            email = form.email,
            rol = form.rol,
            telefono = form.telefono,
            curso = if (form.necesitaCurso) form.curso else "",
            emailPupilo = if (form.necesitaPupilo) form.emailPupilo else ""
        )
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val original = s.usuarios.firstOrNull { it.email == form.emailOriginal }
            val resultado = if (form.esNuevo || original == null) {
                usuarioRepository.crearUsuario(datos, form.password)
            } else {
                usuarioRepository.editarUsuario(original, datos, form.password.ifBlank { null })
            }
            when (resultado) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    _uiState.update { it.copy(guardando = false, form = null, mensaje = resultado.mensaje) }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update {
                        if (resultado.excepcion is AppException.Conflicto) {
                            it.copy(guardando = false, form = it.form?.copy(emailError = resultado.mensaje))
                        } else {
                            it.copy(guardando = false, mensaje = resultado.mensaje)
                        }
                    }
                }
            }
        }
    }

    fun pedirEliminar(u: UsuarioEntity) {
        if (u.email == _uiState.value.emailPropio) {
            _uiState.update { it.copy(mensaje = "No puedes eliminar tu propia cuenta") }
            return
        }
        _uiState.update { it.copy(usuarioAEliminar = u) }
    }

    fun cancelarEliminar() = _uiState.update { it.copy(usuarioAEliminar = null) }

    fun confirmarEliminar() {
        val u = _uiState.value.usuarioAEliminar ?: return
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val r = usuarioRepository.eliminarUsuario(u)
            _uiState.update {
                it.copy(
                    guardando = false,
                    usuarioAEliminar = null,
                    mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()
                )
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        fun filtrar(usuarios: List<UsuarioEntity>, rol: Rol?, busqueda: String): List<UsuarioEntity> {
            val texto = busqueda.trim().lowercase()
            return usuarios
                .filter { rol == null || it.rol == rol.nombre }
                .filter { texto.isEmpty() || it.nombre.lowercase().contains(texto) || it.email.contains(texto) }
                .sortedWith(compareBy<UsuarioEntity> { Rol.todos().indexOfFirst { r -> r.nombre == it.rol } }.thenBy { it.nombre })
        }
    }
}
