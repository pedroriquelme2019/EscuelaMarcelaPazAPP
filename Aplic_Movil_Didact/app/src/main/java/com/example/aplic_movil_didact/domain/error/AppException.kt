package com.example.aplic_movil_didact.domain.error

/**
 * Errores propios de la app (manejo de excepciones, IL 1.3).
 * Los repositorios transforman los errores de red/HTTP en una de estas
 * clases, así los ViewModels muestran un mensaje claro sin saber de Retrofit.
 */
sealed class AppException(mensaje: String) : Exception(mensaje) {

    /** No se pudo conectar al microservicio (apagado, sin internet, IP mala). */
    class SinConexion(
        mensaje: String = "Sin conexión con el servidor. Revisa que los microservicios estén corriendo."
    ) : AppException(mensaje)

    class CredencialesInvalidas(
        mensaje: String = "Correo o contraseña incorrectos"
    ) : AppException(mensaje)

    class NoEncontrado(mensaje: String = "No se encontró lo que buscabas") : AppException(mensaje)

    /** Ej: correo ya registrado, tarea ya entregada (HTTP 409). */
    class Conflicto(mensaje: String) : AppException(mensaje)

    /** Datos que no pasaron la validación (HTTP 400 o validación local). */
    class DatosInvalidos(mensaje: String) : AppException(mensaje)

    class SinPermiso(mensaje: String = "Tu rol no tiene permiso para hacer esto") : AppException(mensaje)

    class Servidor(val codigo: Int, mensaje: String = "Error del servidor ($codigo)") : AppException(mensaje)

    class Desconocido(mensaje: String = "Ocurrió un error inesperado") : AppException(mensaje)
}
