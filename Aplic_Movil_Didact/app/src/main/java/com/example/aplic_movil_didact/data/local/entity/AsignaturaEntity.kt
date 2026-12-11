package com.example.aplic_movil_didact.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/** El id es el mismo que en el microservicio ms-academico (se siembran iguales). */
@Entity(tableName = "asignaturas")
data class AsignaturaEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val descripcion: String,
    val habilitada: Boolean = true,
    val pendiente: Boolean = false
)
