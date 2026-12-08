package com.example.aplic_movil_didact.domain.model

/** Datos del formulario de usuario del administrador (crear / editar). */
data class DatosUsuario(
    val nombre: String,
    val email: String,
    val rol: Rol,
    val telefono: String = "",
    val curso: String = "",
    val emailPupilo: String = ""
)
