package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.model.CURSO_COMPLETO
import com.example.aplic_movil_didact.domain.model.GeneradorInforme
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class InformesUiState(
    val usuario: Usuario? = null,
    val informes: List<InformeEntity> = emptyList(),
    val opcionesAsignatura: List<String> = listOf(CURSO_COMPLETO),
    // Solicitar (UTP)
    val mostrarSolicitud: Boolean = false,
    val asignaturaSeleccionada: String = CURSO_COMPLETO,
    val indicaciones: String = "",
    val indicacionesError: String? = null,
    // Responder (docente)
    val informeAResponder: InformeEntity? = null,
    val borrador: String = "",
    val borradorError: String? = null,
    // Ver / eliminar
    val informeAVer: InformeEntity? = null,
    val informeAEliminar: InformeEntity? = null,
    val guardando: Boolean = false,
    val cargando: Boolean = true,
    val mensaje: String? = null
) {
    val puedeSolicitar: Boolean get() = usuario?.puede(Permiso.SOLICITAR_INFORMES) == true
    val puedeResponder: Boolean get() = usuario?.puede(Permiso.RESPONDER_INFORMES) == true
    val pendientes: Int get() = informes.count { !it.enviado }
}

/** Informes pedagógicos: UTP solicita, docente responde (con borrador automático), UTP lee. */
class InformesViewModel(
    private val sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(InformesUiState(usuario = sesion.actual))
    val uiState: StateFlow<InformesUiState> = _uiState.asStateFlow()

    // se guardan para armar el borrador del informe
    private var entregas: List<EntregaEntity> = emptyList()
    private var totalEstudiantes: Int = 0

    init {
        viewModelScope.launch {
            combine(
                academicoRepository.observarInformes(),
                academicoRepository.observarAsignaturas(soloHabilitadas = false)
            ) { informes, asignaturas -> informes to (listOf(CURSO_COMPLETO) + asignaturas.map { it.nombre }) }
                .collect { (informes, opciones) ->
                    _uiState.update { it.copy(informes = informes, opcionesAsignatura = opciones, cargando = false) }
                }
        }
        viewModelScope.launch {
            combine(academicoRepository.observarEntregas(), usuarioRepository.observarEstudiantes()) { e, est -> e to est.size }
                .collect { (e, total) ->
                    entregas = e
                    totalEstudiantes = total
                }
        }
    }

    // ---- Solicitar (UTP) ----
    fun abrirSolicitud() {
        if (_uiState.value.puedeSolicitar) {
            _uiState.update { it.copy(mostrarSolicitud = true, asignaturaSeleccionada = CURSO_COMPLETO, indicaciones = "", indicacionesError = null) }
        }
    }

    fun cerrarSolicitud() = _uiState.update { it.copy(mostrarSolicitud = false) }
    fun onAsignaturaSeleccionada(v: String) = _uiState.update { it.copy(asignaturaSeleccionada = v) }
    fun onIndicacionesChange(v: String) = _uiState.update { it.copy(indicaciones = v, indicacionesError = null) }

    fun solicitar() {
        val s = _uiState.value
        val usuario = s.usuario ?: return
        if (!s.puedeSolicitar || s.guardando) return
        val error = Validaciones.indicacionesInforme.validar(s.indicaciones)
        if (error != null) {
            vibrador.vibrarError()
            _uiState.update { it.copy(indicacionesError = error) }
            return
        }
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val r = academicoRepository.solicitarInforme(s.asignaturaSeleccionada, s.indicaciones, usuario.nombre)
            if (r is Resultado.Exito) vibrador.vibrarExito()
            _uiState.update {
                it.copy(
                    guardando = false,
                    mostrarSolicitud = r !is Resultado.Exito,
                    mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()
                )
            }
        }
    }

    // ---- Responder (docente) ----
    fun abrirRespuesta(informe: InformeEntity) {
        val s = _uiState.value
        val usuario = s.usuario ?: return
        if (!s.puedeResponder || informe.enviado) return
        val borrador = GeneradorInforme.generar(informe.asignatura, entregas, totalEstudiantes, usuario.nombre, reloj())
        _uiState.update { it.copy(informeAResponder = informe, borrador = borrador, borradorError = null) }
    }

    fun cerrarRespuesta() = _uiState.update { it.copy(informeAResponder = null) }
    fun onBorradorChange(v: String) = _uiState.update { it.copy(borrador = v, borradorError = null) }

    fun enviarRespuesta() {
        val s = _uiState.value
        val informe = s.informeAResponder ?: return
        val usuario = s.usuario ?: return
        if (s.guardando) return
        val error = Validaciones.contenidoInforme.validar(s.borrador)
        if (error != null) {
            vibrador.vibrarError()
            _uiState.update { it.copy(borradorError = error) }
            return
        }
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val r = academicoRepository.responderInforme(informe, s.borrador, usuario.nombre)
            if (r is Resultado.Exito) vibrador.vibrarExito()
            _uiState.update {
                it.copy(
                    guardando = false,
                    informeAResponder = if (r is Resultado.Exito) null else it.informeAResponder,
                    mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()
                )
            }
        }
    }

    // ---- Ver / eliminar ----
    fun ver(informe: InformeEntity) = _uiState.update { it.copy(informeAVer = informe) }
    fun cerrarVer() = _uiState.update { it.copy(informeAVer = null) }

    fun pedirEliminar(informe: InformeEntity) {
        if (_uiState.value.puedeSolicitar && !informe.enviado) _uiState.update { it.copy(informeAEliminar = informe) }
    }

    fun cancelarEliminar() = _uiState.update { it.copy(informeAEliminar = null) }

    fun confirmarEliminar() {
        val informe = _uiState.value.informeAEliminar ?: return
        viewModelScope.launch {
            val r = academicoRepository.eliminarInforme(informe)
            _uiState.update {
                it.copy(informeAEliminar = null, mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError())
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }
}
