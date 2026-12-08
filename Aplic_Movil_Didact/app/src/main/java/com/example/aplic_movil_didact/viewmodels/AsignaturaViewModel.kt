package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.model.CatalogoTareas
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Tarea
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.utils.Notas
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Una tarea con la info que necesita la tarjeta (para el estudiante y para el docente/UTP). */
data class TareaConEstado(
    val tarea: Tarea,
    val entregaPropia: EntregaEntity?,
    val entregas: List<EntregaEntity>,
    val totalEstudiantes: Int
) {
    val entregaron: Int get() = entregas.size
    val calificadas: Int get() = entregas.count { it.calificada }
    val porRevisar: Int get() = entregaron - calificadas
    val promedio: Float? get() = Notas.promedio(entregas.mapNotNull { it.calificacion })
    val progreso: Float get() = if (totalEstudiantes > 0) (entregaron.toFloat() / totalEstudiantes).coerceAtMost(1f) else 0f
}

data class UnidadConTareas(val unidad: UnidadEntity, val tareas: List<TareaConEstado>)

data class AsignaturaUiState(
    val usuario: Usuario? = null,
    val asignaturaId: Int = 0,
    val asignaturaNombre: String = "",
    val unidades: List<UnidadConTareas> = emptyList(),
    val cargando: Boolean = true,
    val mensaje: String? = null
) {
    val esEstudiante: Boolean get() = usuario?.puede(Permiso.ENTREGAR_TAREAS) == true
    val puedeHabilitar: Boolean get() = usuario?.puede(Permiso.HABILITAR_CONTENIDO) == true
    val puedeCalificar: Boolean get() = usuario?.puede(Permiso.CALIFICAR) == true
}

/** Detalle de una asignatura: sus unidades (pestañas deslizables) y las tareas de cada una. */
class AsignaturaViewModel(
    private val sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AsignaturaUiState(usuario = sesion.actual))
    val uiState: StateFlow<AsignaturaUiState> = _uiState.asStateFlow()
    private var trabajo: Job? = null

    fun cargar(asignaturaId: Int, asignaturaNombre: String) {
        if (trabajo != null && _uiState.value.asignaturaId == asignaturaId) return
        trabajo?.cancel()
        val usuario = sesion.actual
        _uiState.update { it.copy(usuario = usuario, asignaturaId = asignaturaId, asignaturaNombre = asignaturaNombre, cargando = true) }

        val soloHabilitadas = usuario?.puede(Permiso.HABILITAR_CONTENIDO) != true
        // El estudiante solo ve SUS entregas; docente y UTP ven todas para contar quién entregó.
        val entregas = if (usuario != null && usuario.puede(Permiso.ENTREGAR_TAREAS))
            academicoRepository.observarEntregasDe(usuario.email)
        else academicoRepository.observarEntregas()

        trabajo = viewModelScope.launch {
            combine(
                academicoRepository.observarUnidades(asignaturaId, soloHabilitadas),
                entregas,
                usuarioRepository.observarEstudiantes()
            ) { unidades, listaEntregas, estudiantes ->
                construirUnidades(asignaturaNombre, unidades, listaEntregas, estudiantes.size, usuario?.email)
            }.collect { lista ->
                _uiState.update { it.copy(unidades = lista, cargando = false) }
            }
        }
    }

    fun toggleUnidad(unidad: UnidadEntity) {
        if (!_uiState.value.puedeHabilitar) return
        viewModelScope.launch {
            val r = academicoRepository.cambiarEstadoUnidad(unidad)
            _uiState.update { it.copy(mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()) }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        /** Junta unidades + catálogo de tareas + entregas. Es lógica pura (se prueba sin Android). */
        fun construirUnidades(
            asignatura: String,
            unidades: List<UnidadEntity>,
            entregas: List<EntregaEntity>,
            totalEstudiantes: Int,
            emailUsuario: String?
        ): List<UnidadConTareas> = unidades.map { unidad ->
            val tareas = CatalogoTareas.tareasDe(unidad.titulo).map { tarea ->
                val deLaTarea = entregas.filter {
                    it.asignatura == asignatura && it.unidadTitulo == unidad.titulo && it.tareaTitle == tarea.titulo
                }
                TareaConEstado(
                    tarea = tarea,
                    entregaPropia = deLaTarea.firstOrNull { it.estudianteEmail == emailUsuario },
                    entregas = deLaTarea,
                    totalEstudiantes = totalEstudiantes
                )
            }
            UnidadConTareas(unidad, tareas)
        }
    }
}
