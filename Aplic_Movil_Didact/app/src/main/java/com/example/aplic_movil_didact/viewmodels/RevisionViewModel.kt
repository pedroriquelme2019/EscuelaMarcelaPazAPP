package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import com.example.aplic_movil_didact.utils.Notas
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Cuando viene, la pantalla muestra solo las entregas de esa tarea (botón "Revisar"). */
data class FiltroTarea(val tareaTitle: String, val asignatura: String, val unidadTitulo: String)

enum class FiltroEstado(val etiqueta: String) { TODAS("Todas"), PENDIENTES("Por revisar"), CALIFICADAS("Calificadas") }

data class GrupoEntregas(val asignatura: String, val promedio: Float?, val entregas: List<EntregaEntity>)

/** Resumen calculado de las entregas (lógica pura, se prueba aparte). */
data class ResumenRevision(
    val grupos: List<GrupoEntregas>,
    val total: Int,
    val pendientes: Int,
    val calificadas: Int,
    val promedio: Float?,
    val entregaron: Int,
    val totalEstudiantes: Int,
    val faltan: List<String>
)

data class RevisionUiState(
    val filtroTarea: FiltroTarea? = null,
    val filtroEstado: FiltroEstado = FiltroEstado.TODAS,
    val resumen: ResumenRevision = ResumenRevision(emptyList(), 0, 0, 0, null, 0, 0, emptyList()),
    val puedeCalificar: Boolean = false,
    val puedeDevolver: Boolean = false,
    val entregaSeleccionada: EntregaEntity? = null,
    val notaTexto: String = "",
    val observacion: String = "",
    val notaError: String? = null,
    val observacionError: String? = null,
    val confirmarDevolucion: Boolean = false,
    val guardando: Boolean = false,
    val cargando: Boolean = true,
    val mensaje: String? = null
)

/** Revisión de avances (docente califica / devuelve; UTP solo mira). */
class RevisionViewModel(
    private val sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val vibrador: Vibrador
) : ViewModel() {

    private val filtroEstado = MutableStateFlow(FiltroEstado.TODAS)
    private val _uiState = MutableStateFlow(RevisionUiState())
    val uiState: StateFlow<RevisionUiState> = _uiState.asStateFlow()
    private var trabajo: Job? = null
    private var cargado = false

    fun cargar(filtro: FiltroTarea?) {
        if (cargado && _uiState.value.filtroTarea == filtro) return
        cargado = true
        trabajo?.cancel()
        val usuario = sesion.actual
        _uiState.update {
            it.copy(
                filtroTarea = filtro,
                puedeCalificar = usuario?.puede(Permiso.CALIFICAR) == true,
                puedeDevolver = usuario?.puede(Permiso.DEVOLVER_ENTREGAS) == true
            )
        }
        trabajo = viewModelScope.launch {
            combine(
                academicoRepository.observarEntregas(),
                usuarioRepository.observarEstudiantes(),
                filtroEstado
            ) { entregas, estudiantes, estado ->
                estado to calcularResumen(entregas, estudiantes, filtro, estado)
            }.collect { (estado, resumen) ->
                _uiState.update { s ->
                    // si la entrega abierta cambió (ej: llegó la nota desde el servidor) se actualiza
                    val seleccionada = s.entregaSeleccionada?.let { sel ->
                        resumen.grupos.flatMap { it.entregas }.firstOrNull { it.id == sel.id } ?: sel
                    }
                    s.copy(filtroEstado = estado, resumen = resumen, cargando = false, entregaSeleccionada = seleccionada)
                }
            }
        }
    }

    fun cambiarFiltro(estado: FiltroEstado) {
        filtroEstado.value = estado
    }

    fun seleccionar(entrega: EntregaEntity) = _uiState.update {
        it.copy(
            entregaSeleccionada = entrega,
            notaTexto = entrega.calificacion?.let { n -> Notas.formato(n) } ?: "",
            observacion = entrega.observacion.orEmpty(),
            notaError = null,
            observacionError = null,
            confirmarDevolucion = false
        )
    }

    fun cerrarDetalle() = _uiState.update { it.copy(entregaSeleccionada = null, confirmarDevolucion = false) }

    /** La nota se escribe SOLO con punto. Si el teclado pone coma, se cambia por punto. */
    fun onNotaChange(v: String) = _uiState.update { it.copy(notaTexto = Notas.limpiarEntrada(v), notaError = null) }

    fun onObservacionChange(v: String) = _uiState.update { it.copy(observacion = v, observacionError = null) }

    fun guardarCalificacion() {
        val s = _uiState.value
        val entrega = s.entregaSeleccionada ?: return
        if (!s.puedeCalificar || s.guardando) return
        val notaError = Validaciones.nota.validar(s.notaTexto)
        val observacionError = Validaciones.observacion.validar(s.observacion)
        val nota = Notas.parsear(s.notaTexto)
        if (notaError != null || observacionError != null || nota == null) {
            vibrador.vibrarError()
            _uiState.update { it.copy(notaError = notaError, observacionError = observacionError) }
            return
        }
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val r = academicoRepository.calificar(entrega, nota, s.observacion)
            if (r is Resultado.Exito) vibrador.vibrarExito() else vibrador.vibrarError()
            _uiState.update {
                it.copy(
                    guardando = false,
                    entregaSeleccionada = if (r is Resultado.Exito) null else it.entregaSeleccionada,
                    mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()
                )
            }
        }
    }

    fun pedirDevolucion() {
        if (_uiState.value.puedeDevolver) _uiState.update { it.copy(confirmarDevolucion = true) }
    }

    fun cancelarDevolucion() = _uiState.update { it.copy(confirmarDevolucion = false) }

    fun confirmarDevolucion() {
        val s = _uiState.value
        val entrega = s.entregaSeleccionada ?: return
        if (!s.puedeDevolver || s.guardando) return
        _uiState.update { it.copy(guardando = true) }
        viewModelScope.launch {
            val r = academicoRepository.devolverEntrega(entrega)
            _uiState.update {
                it.copy(
                    guardando = false,
                    confirmarDevolucion = false,
                    entregaSeleccionada = if (r is Resultado.Exito) null else it.entregaSeleccionada,
                    mensaje = if (r is Resultado.Exito) r.mensaje else r.mensajeError()
                )
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null) }

    companion object {
        fun calcularResumen(
            todas: List<EntregaEntity>,
            estudiantes: List<UsuarioEntity>,
            filtro: FiltroTarea?,
            estado: FiltroEstado
        ): ResumenRevision {
            val entregas = if (filtro == null) todas else todas.filter {
                it.tareaTitle == filtro.tareaTitle && it.asignatura == filtro.asignatura && it.unidadTitulo == filtro.unidadTitulo
            }
            val visibles = when (estado) {
                FiltroEstado.TODAS -> entregas
                FiltroEstado.PENDIENTES -> entregas.filter { !it.calificada }
                FiltroEstado.CALIFICADAS -> entregas.filter { it.calificada }
            }
            // primero las que faltan por revisar, para que no se pierdan
            val grupos = visibles
                .sortedWith(compareBy<EntregaEntity> { it.calificada }.thenByDescending { it.fechaEntrega })
                .groupBy { it.asignatura }
                .map { (asignatura, lista) -> GrupoEntregas(asignatura, Notas.promedio(lista.mapNotNull { it.calificacion }), lista) }
            val emailsQueEntregaron = entregas.map { it.estudianteEmail }.toSet()
            return ResumenRevision(
                grupos = grupos,
                total = entregas.size,
                pendientes = entregas.count { !it.calificada },
                calificadas = entregas.count { it.calificada },
                promedio = Notas.promedio(entregas.mapNotNull { it.calificacion }),
                entregaron = estudiantes.count { it.email in emailsQueEntregaron },
                totalEstudiantes = estudiantes.size,
                faltan = estudiantes.filter { it.email !in emailsQueEntregaron }.map { it.nombre }
            )
        }
    }
}
