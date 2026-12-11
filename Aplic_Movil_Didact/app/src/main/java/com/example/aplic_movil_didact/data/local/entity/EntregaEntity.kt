package com.example.aplic_movil_didact.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entrega de una tarea.
 * - id > 0: es el id que le dio el microservicio (ya está sincronizada).
 * - id < 0: id temporal, se guardó sin conexión y está pendiente de subir.
 * El índice único evita que un estudiante entregue 2 veces la misma tarea,
 * aunque cierre la app o cierre sesión.
 * fotoPath es solo local (la foto del cuaderno queda en el teléfono).
 */
@Entity(
    tableName = "entregas",
    indices = [Index(value = ["estudianteEmail", "asignatura", "unidadTitulo", "tareaTitle"], unique = true)]
)
data class EntregaEntity(
    @PrimaryKey val id: Long,
    val estudianteEmail: String,
    val estudianteNombre: String,
    val asignatura: String,
    val unidadTitulo: String,
    val tareaTitle: String,
    val respuestaTexto: String,
    val nombreArchivo: String? = null,
    val fotoPath: String? = null,
    val fechaEntrega: Long = 0L,
    val calificacion: Float? = null,
    val observacion: String? = null,
    val calificada: Boolean = false,
    val pendiente: Boolean = false
)
