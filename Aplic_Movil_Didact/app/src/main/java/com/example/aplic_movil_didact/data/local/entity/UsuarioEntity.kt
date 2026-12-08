package com.example.aplic_movil_didact.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Copia local (caché) de los usuarios del microservicio ms-usuarios.
 * - passwordHash: hash SHA-256 para poder entrar sin conexión (nunca texto plano).
 * - fotoPath: la foto de perfil es SOLO local (queda en el teléfono).
 * - pendiente: true si hay cambios del perfil que todavía no se suben al servidor.
 */
@Entity(tableName = "usuarios")
data class UsuarioEntity(
    @PrimaryKey val email: String,
    val remoteId: Long? = null,
    val nombre: String,
    val rol: String,
    val passwordHash: String = "",
    val telefono: String = "",
    val curso: String = "",
    val emailPupilo: String = "",
    val fotoPath: String? = null,
    val pendiente: Boolean = false
)
