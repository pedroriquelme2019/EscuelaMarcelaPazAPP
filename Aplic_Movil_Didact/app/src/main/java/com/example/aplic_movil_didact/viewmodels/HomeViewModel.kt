package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.FeriadosRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.model.Feriado
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val usuario: Usuario? = null,
    val asignaturas: List<AsignaturaEntity> = emptyList(),
    val cargandoAsignaturas: Boolean = true,
    val feriados: List<Feriado> = emptyList(),
    val cargandoFeriados: Boolean = false,
    val errorFeriados: String? = null,
    val mensaje: String? = null
) {
    /** Solo UTP puede habilitar/deshabilitar (y por eso ve también las deshabilitadas). */
    val puedeHabilitar: Boolean get() = usuario?.puede(Permiso.HABILITAR_CONTENIDO) == true
    val clavesFeriados: Set<String> get() = feriados.map { it.clave }.toSet()

    fun feriadosDe(clave: String): List<Feriado> = feriados.filter { it.clave == clave }
}

/** Inicio: asignaturas (Room) + calendario con feriados (API externa Boostr). */
class HomeViewModel(
    sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val feriadosRepository: FeriadosRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState(usuario = sesion.actual))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        val soloHabilitadas = !_uiState.value.puedeHabilitar
        viewModelScope.launch {
            academicoRepository.observarAsignaturas(soloHabilitadas).collect { lista ->
                _uiState.update { it.copy(asignaturas = lista, cargandoAsignaturas = false) }
            }
        }
        cargarFeriados()
    }

    fun cargarFeriados(forzar: Boolean = false) {
        _uiState.update { it.copy(cargandoFeriados = true, errorFeriados = null) }
        viewModelScope.launch {
            when (val r = feriadosRepository.obtenerFeriados(forzar)) {
                is Resultado.Exito -> _uiState.update { it.copy(feriados = r.datos, cargandoFeriados = false) }
                is Resultado.Error -> _uiState.update { it.copy(cargandoFeriados = false, errorFeriados = r.mensaje) }
            }
        }
    }

    fun toggleAsignatura(asignatura: AsignaturaEntity) {
        if (!_uiState.value.puedeHabilitar) return
        viewModelScope.launch {
            val r = academicoRepository.cambiarEstadoAsignatura(asignatura)
            _uiState.update { it.copy(mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()) }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }
}
