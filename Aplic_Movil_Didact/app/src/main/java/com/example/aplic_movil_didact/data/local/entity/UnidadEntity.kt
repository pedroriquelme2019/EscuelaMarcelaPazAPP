package com.example.aplic_movil_didact.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "unidades")
data class UnidadEntity(
    @PrimaryKey val id: Int,
    val asignaturaId: Int,
    val titulo: String,
    val habilitada: Boolean = true,
    val pendiente: Boolean = false
)
