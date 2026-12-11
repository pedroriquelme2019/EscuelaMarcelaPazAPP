package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Notificador
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.utils.Notas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GrupoNotas(val asignatura: String, val promedio: Float?, val entregas: List<EntregaEntity>)

data class NotasUiState(
    val esApoderado: Boolean = false,
    val sinPupilo: Boolean = false,
    val estudianteEmail: String = "",
    val estudianteNombre: String = "",
    val grupos: List<GrupoNotas> = emptyList(),
    val totalEntregas: Int = 0,
    val calificadas: Int = 0,
    val enRevision: Int = 0,
    val bajoCuatro: Int = 0,
    val promedioGeneral: Float? = null,
    val cargando: Boolean = true
)

/**
 * "Mis notas" del estudiante y "Mi pupilo" del apoderado (misma lógica, distinto correo).
 * Cuando aparece una nota nueva (llegó del servidor en la sincronización) se avisa
 * con una NOTIFICACIÓN del teléfono.
 */
class NotasViewModel(
    sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val usuarioRepository: UsuarioRepository,
    private val notificador: Notificador
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotasUiState())
    val uiState: StateFlow<NotasUiState> = _uiState.asStateFlow()

    /** ids de entregas ya calificadas que el usuario ya vio (null = todavía no carga nada). */
    private var calificadasConocidas: Set<Long>? = null

    init {
        val usuario = sesion.actual
        val esApoderado = usuario is Apoderado
        val email = when (usuario) {
            is Apoderado -> usuario.emailPupilo
            null -> ""
            else -> usuario.email
        }
        if (email.isBlank()) {
            _uiState.update { it.copy(esApoderado = esApoderado, sinPupilo = esApoderado, cargando = false) }
        } else {
            _uiState.update { it.copy(esApoderado = esApoderado, estudianteEmail = email) }
            viewModelScope.launch {
                combine(
                    academicoRepository.observarEntregasDe(email),
                    usuarioRepository.observarUsuario(email)
                ) { entregas, estudiante -> entregas to (estudiante?.nombre ?: entregas.firstOrNull()?.estudianteNombre ?: email) }
                    .collect { (entregas, nombre) ->
                        _uiState.update { calcular(it, entregas, nombre) }
                        avisarNotasNuevas(entregas, nombre)
                    }
            }
        }
    }

    private fun avisarNotasNuevas(entregas: List<EntregaEntity>, nombre: String) {
        val calificadas = entregas.filter { it.calificada && it.calificacion != null }
        val conocidas = calificadasConocidas
        calificadasConocidas = calificadas.map { it.id }.toSet()
        if (conocidas == null) return // primera carga: no se avisa lo que ya estaba
        val nuevas = calificadas.filter { it.id !in conocidas }
        if (nuevas.isEmpty() || !notificador.puedeNotificar()) return
        val titulo = if (_uiState.value.esApoderado) "Nueva nota de $nombre" else "¡Tienes una nota nueva!"
        val mensaje = if (nuevas.size == 1) {
            val e = nuevas.first()
            "${e.tareaTitle} de ${e.asignatura}: ${Notas.formato(e.calificacion ?: 0f)}"
        } else {
            "Se publicaron ${nuevas.size} notas nuevas"
        }
        notificador.notificar(titulo, mensaje)
    }

    companion object {
        fun calcular(base: NotasUiState, entregas: List<EntregaEntity>, nombre: String): NotasUiState {
            val notas = entregas.mapNotNull { it.calificacion }
            return base.copy(
                estudianteNombre = nombre,
                grupos = entregas.groupBy { it.asignatura }.map { (asignatura, lista) ->
                    GrupoNotas(asignatura, Notas.promedio(lista.mapNotNull { it.calificacion }), lista)
                },
                totalEntregas = entregas.size,
                calificadas = notas.size,
                enRevision = entregas.size - notas.size,
                bajoCuatro = notas.count { !Notas.estaAprobada(it) },
                promedioGeneral = Notas.promedio(notas),
                cargando = false
            )
        }
    }
}
