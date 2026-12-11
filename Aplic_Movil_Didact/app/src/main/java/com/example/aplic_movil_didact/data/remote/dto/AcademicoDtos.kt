package com.example.aplic_movil_didact.data.remote.dto

// DTOs del microservicio ms-academico (puerto 8082).

data class AsignaturaDto(
    val id: Int = 0,
    val nombre: String = "",
    val descripcion: String = "",
    val habilitada: Boolean = true
)

data class UnidadDto(
    val id: Int = 0,
    val asignaturaId: Int = 0,
    val titulo: String = "",
    val habilitada: Boolean = true
)

data class EstadoRequest(val habilitada: Boolean = true)

data class EntregaDto(
    val id: Long? = null,
    val estudianteEmail: String = "",
    val estudianteNombre: String = "",
    val asignatura: String = "",
    val unidadTitulo: String = "",
    val tareaTitulo: String = "",
    val respuestaTexto: String? = null,
    val nombreArchivo: String? = null,
    val fechaEntrega: Long? = null,
    val calificacion: Double? = null,
    val observacion: String? = null,
    val estado: String = ESTADO_ENTREGADA
) {
    companion object {
        const val ESTADO_ENTREGADA = "ENTREGADA"
        const val ESTADO_CALIFICADA = "CALIFICADA"
    }
}

data class CalificacionRequest(val calificacion: Double = 0.0, val observacion: String? = null)

data class InformeDto(
    val id: Long? = null,
    val asignatura: String = "",
    val indicaciones: String? = null,
    val solicitadoPor: String = "",
    val fechaSolicitud: Long? = null,
    val contenido: String? = null,
    val respondidoPor: String? = null,
    val fechaRespuesta: Long? = null,
    val enviado: Boolean = false
)

data class RespuestaInformeRequest(val contenido: String = "", val respondidoPor: String = "")
