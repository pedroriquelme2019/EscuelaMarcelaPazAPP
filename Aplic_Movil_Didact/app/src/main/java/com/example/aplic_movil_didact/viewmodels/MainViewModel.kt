package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.Pestana
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MainUiState(
    val usuario: Usuario? = null,
    val pestanas: List<Pestana> = emptyList(),
    /** null = todavía no se sabe; true/false = respondió o no el microservicio. */
    val usuariosEnLinea: Boolean? = null,
    val academicoEnLinea: Boolean? = null,
    val sincronizando: Boolean = false,
    val ultimaSincronizacion: Long? = null,
    val mensaje: String? = null
) {
    val enLinea: Boolean get() = usuariosEnLinea == true && academicoEnLinea == true
    val sinConexion: Boolean get() = usuariosEnLinea == false || academicoEnLinea == false
}

/**
 * ViewModel de la pantalla principal (la que tiene las pestañas).
 * - Sabe quién inició sesión y qué pestañas le tocan según su rol.
 * - Sincroniza con los microservicios cada cierto tiempo ("tiempo real"):
 *   sube lo pendiente y baja lo nuevo a Room. Las pantallas observan Room y se actualizan solas.
 */
class MainViewModel(
    private val sesion: SesionManager,
    private val usuarioRepository: UsuarioRepository,
    private val academicoRepository: AcademicoRepository,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    // se parte con el usuario actual para no "parpadear" mientras llega el primer valor
    private val _uiState = MutableStateFlow(MainUiState(usuario = sesion.actual, pestanas = sesion.actual?.pestanas().orEmpty()))
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            sesion.usuario.collect { u ->
                _uiState.update { it.copy(usuario = u, pestanas = u?.pestanas().orEmpty()) }
            }
        }
    }

    /** Qué correo de estudiante hay que bajar según el rol (null = todas las entregas). */
    fun correoParaEntregas(usuario: Usuario): String? = when {
        usuario.puede(Permiso.ENTREGAR_TAREAS) -> usuario.email
        usuario is Apoderado -> usuario.emailPupilo
        else -> null
    }

    fun sincronizar(manual: Boolean = false) {
        val usuario = sesion.actual ?: return
        if (_uiState.value.sincronizando) return
        _uiState.update { it.copy(sincronizando = true) }
        viewModelScope.launch {
            val usuariosOk = usuarioRepository.servidorDisponible()
            val academicoOk = academicoRepository.servidorDisponible()
            var errores = 0
            var subidos = 0

            if (usuariosOk) {
                (usuarioRepository.sincronizarPendientes() as? Resultado.Exito)?.let { subidos += it.datos }
                when {
                    usuario.puede(Permiso.GESTIONAR_USUARIOS) -> usuarioRepository.refrescarUsuarios()
                    usuario.puede(Permiso.REVISAR_ENTREGAS) || usuario.puede(Permiso.VER_AVANCES) ->
                        usuarioRepository.refrescarUsuarios(Rol.Estudiante)
                    else -> null
                }?.let { if (it is Resultado.Error) errores++ }
            }
            if (academicoOk && !usuario.puede(Permiso.GESTIONAR_USUARIOS)) {
                when (val r = academicoRepository.sincronizarTodo(correoParaEntregas(usuario))) {
                    is Resultado.Exito -> subidos += r.datos
                    is Resultado.Error -> errores++
                }
            }

            val mensaje = when {
                !manual -> null
                !usuariosOk || !academicoOk -> "Sin conexión con los microservicios: estás viendo lo guardado en el teléfono"
                errores > 0 -> "Se sincronizó con algunos errores"
                subidos > 0 -> "Sincronizado: se subieron $subidos cambios pendientes"
                else -> "Todo al día"
            }
            _uiState.update {
                it.copy(
                    sincronizando = false,
                    usuariosEnLinea = usuariosOk,
                    academicoEnLinea = academicoOk,
                    ultimaSincronizacion = if (usuariosOk || academicoOk) reloj() else it.ultimaSincronizacion,
                    mensaje = mensaje ?: it.mensaje
                )
            }
        }
    }

    fun cerrarSesion() {
        usuarioRepository.cerrarSesion()
        _uiState.update { MainUiState() }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }
}
