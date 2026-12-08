package com.example.aplic_movil_didact.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Informe pedagógico: UTP lo solicita -> el docente lo responde -> UTP lo lee.
 * Mismo criterio de ids que las entregas (negativo = pendiente de subir).
 */
@Entity(tableName = "informes")
data class InformeEntity(
    @PrimaryKey val id: Long,
    val asignatura: String,
    val indicaciones: String = "",
    val solicitadoPor: String,
    val fechaSolicitud: Long = 0L,
    val contenido: String? = null,
    val respondidoPor: String? = null,
    val fechaRespuesta: Long? = null,
    val enviado: Boolean = false,
    val pendiente: Boolean = false
)
