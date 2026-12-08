package com.example.aplic_movil_didact.data.remote.dto

// DTOs del microservicio ms-usuarios (puerto 8081).
// Todos los campos tienen valor por defecto: así Gson usa el constructor vacío
// y no quedan nulls escondidos en campos que Kotlin cree que no son null.

data class UsuarioDto(
    val id: Long? = null,
    val nombre: String = "",
    val email: String = "",
    val rol: String = "",
    val telefono: String? = null,
    val curso: String? = null,
    val emailPupilo: String? = null,
    val activo: Boolean = true
)

data class LoginRequest(val email: String = "", val password: String = "")

data class RegistroRequest(
    val nombre: String = "",
    val email: String = "",
    val password: String = "",
    val telefono: String? = null,
    val curso: String? = null,
    val emailPupilo: String? = null
)

data class RecuperarRequest(val email: String = "")

/** El microservicio devuelve el código para la demo (en producción se mandaría por correo). */
data class RecuperarResponse(val mensaje: String = "", val codigo: String? = null)

data class RestablecerRequest(val email: String = "", val codigo: String = "", val nuevaPassword: String = "")

/** Lo usa el administrador para crear/editar, y el perfil para actualizar los datos propios. */
data class UsuarioRequest(
    val nombre: String = "",
    val email: String = "",
    val rol: String = "",
    val password: String? = null,
    val telefono: String? = null,
    val curso: String? = null,
    val emailPupilo: String? = null
)

data class CambioPasswordRequest(val passwordActual: String = "", val passwordNueva: String = "")

data class MensajeDto(val mensaje: String = "")

/** Formato de error que devuelven los dos microservicios. */
data class ErrorDto(val status: Int = 0, val error: String = "", val mensaje: String? = null)

data class SaludDto(val servicio: String = "", val estado: String = "")
