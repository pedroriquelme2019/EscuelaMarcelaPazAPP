package com.example.aplic_movil_didact.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.recursos.Notificador
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.domain.model.CatalogoTareas
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import com.example.aplic_movil_didact.utils.Texto
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TareaUiState(
    val asignatura: String = "",
    val unidad: String = "",
    val tareaTitulo: String = "",
    val descripcion: String = "",
    val estudianteNombre: String = "",
    val cargando: Boolean = true,
    val entregaExistente: EntregaEntity? = null,
    val respuesta: String = "",
    val respuestaError: String? = null,
    val nombreArchivo: String? = null,
    val fotoPath: String? = null,
    val enviando: Boolean = false,
    val permisoCamaraDenegado: Boolean = false,
    val mensaje: String? = null,
    val mensajeError: String? = null,
    val intentosFallidos: Int = 0
) {
    val palabras: Int get() = Texto.contarPalabras(respuesta)
    val yaEntregada: Boolean get() = entregaExistente != null
    val tieneContenido: Boolean get() = respuesta.isNotBlank() || nombreArchivo != null || fotoPath != null
    val puedeEnviar: Boolean get() = !enviando && !yaEntregada && tieneContenido
}

/**
 * Entrega de una tarea (estudiante). Puede escribir, adjuntar un archivo y/o
 * sacar una foto del cuaderno con la CÁMARA (recurso nativo).
 */
class TareaViewModel(
    private val sesion: SesionManager,
    private val academicoRepository: AcademicoRepository,
    private val notificador: Notificador,
    private val vibrador: Vibrador
) : ViewModel() {

    private val _uiState = MutableStateFlow(TareaUiState())
    val uiState: StateFlow<TareaUiState> = _uiState.asStateFlow()
    private var trabajo: Job? = null

    fun cargar(tareaTitulo: String, asignatura: String, unidad: String) {
        val s = _uiState.value
        if (trabajo != null && s.tareaTitulo == tareaTitulo && s.asignatura == asignatura && s.unidad == unidad) return
        trabajo?.cancel()
        val usuario = sesion.actual ?: return
        val descripcion = CatalogoTareas.tareasDe(unidad).firstOrNull { it.titulo == tareaTitulo }?.descripcion.orEmpty()
        _uiState.update {
            it.copy(
                asignatura = asignatura, unidad = unidad, tareaTitulo = tareaTitulo,
                descripcion = descripcion, estudianteNombre = usuario.nombre, cargando = true
            )
        }
        // Se observa en Room si ya la entregó: el bloqueo se mantiene aunque cierre la app
        trabajo = viewModelScope.launch {
            academicoRepository.observarEntrega(usuario.email, asignatura, unidad, tareaTitulo).collect { entrega ->
                _uiState.update { it.copy(entregaExistente = entrega, cargando = false) }
            }
        }
    }

    fun onRespuestaChange(v: String) = _uiState.update { it.copy(respuesta = v, respuestaError = null) }

    fun onArchivoSeleccionado(nombre: String?) = _uiState.update { it.copy(nombreArchivo = nombre, respuestaError = null) }
    fun quitarArchivo() = _uiState.update { it.copy(nombreArchivo = null) }

    fun onFotoTomada(path: String) = _uiState.update { it.copy(fotoPath = path, respuestaError = null, permisoCamaraDenegado = false) }
    fun quitarFoto() = _uiState.update { it.copy(fotoPath = null) }
    fun onPermisoCamara(concedido: Boolean) = _uiState.update { it.copy(permisoCamaraDenegado = !concedido) }

    fun entregar() {
        val s = _uiState.value
        val usuario = sesion.actual ?: return
        if (s.enviando || s.yaEntregada) return

        val error = when {
            !s.tieneContenido -> "Escribe tu respuesta, adjunta un archivo o saca una foto"
            else -> Validaciones.respuestaTarea.validar(s.respuesta)
        }
        if (error != null) {
            vibrador.vibrarError()
            _uiState.update { it.copy(respuestaError = error, intentosFallidos = it.intentosFallidos + 1) }
            return
        }

        _uiState.update { it.copy(enviando = true, mensajeError = null) }
        viewModelScope.launch {
            val resultado = academicoRepository.entregarTarea(
                estudianteEmail = usuario.email,
                estudianteNombre = usuario.nombre,
                asignatura = s.asignatura,
                unidadTitulo = s.unidad,
                tareaTitle = s.tareaTitulo,
                respuestaTexto = s.respuesta,
                nombreArchivo = s.nombreArchivo ?: s.fotoPath?.substringAfterLast('/'),
                fotoPath = s.fotoPath
            )
            when (resultado) {
                is Resultado.Exito -> {
                    vibrador.vibrarExito()
                    // Comprobante de entrega como notificación (recurso nativo)
                    if (notificador.puedeNotificar()) {
                        notificador.notificar(
                            "Comprobante de entrega",
                            "Entregaste ${s.tareaTitulo} de ${s.asignatura} (${s.unidad})"
                        )
                    }
                    _uiState.update { it.copy(enviando = false, mensaje = resultado.mensaje) }
                }
                is Resultado.Error -> {
                    vibrador.vibrarError()
                    _uiState.update { it.copy(enviando = false, mensajeError = resultado.mensaje) }
                }
            }
        }
    }

    fun mensajeMostrado() = _uiState.update { it.copy(mensaje = null, mensajeError = null) }
}
