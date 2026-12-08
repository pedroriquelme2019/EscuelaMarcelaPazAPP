package com.example.aplic_movil_didact.domain.model

/**
 * Usuario que inició sesión (modelo de dominio, no es la tabla de Room).
 *
 * POO (IE 1.3.1):
 * - Clase abstracta con lo común a todos (email, nombre, teléfono, foto).
 * - Cada tipo de usuario HEREDA y agrega lo suyo (curso, pupilo, etc.).
 * - descripcionCorta() y saludo() se sobrescriben en cada subclase (polimorfismo):
 *   la pantalla de Ajustes llama usuario.descripcionCorta() sin saber qué tipo es.
 */
abstract class Usuario(
    val email: String,
    val nombre: String,
    val telefono: String = "",
    val fotoPath: String? = null,
    val remoteId: Long? = null
) {
    abstract val rol: Rol

    /** Texto corto que sale bajo el nombre del usuario. */
    abstract fun descripcionCorta(): String

    open fun saludo(): String = "Hola, ${primerNombre()}"

    fun puede(permiso: Permiso): Boolean = rol.tiene(permiso)

    fun pestanas(): List<Pestana> = rol.pestanas

    fun primerNombre(): String =
        nombre.trim().split(Regex("\\s+")).firstOrNull { it.isNotBlank() } ?: nombre

    fun iniciales(): String =
        nombre.trim().split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
            .ifBlank { "?" }

    override fun equals(other: Any?): Boolean =
        other is Usuario && other.rol == rol && other.email == email && other.nombre == nombre &&
            other.telefono == telefono && other.fotoPath == fotoPath && other.remoteId == remoteId

    override fun hashCode(): Int = email.hashCode()

    override fun toString(): String = "${rol.nombre}($email)"
}

class Estudiante(
    email: String,
    nombre: String,
    telefono: String = "",
    fotoPath: String? = null,
    remoteId: Long? = null,
    val curso: String = CURSO_POR_DEFECTO
) : Usuario(email, nombre, telefono, fotoPath, remoteId) {
    override val rol: Rol get() = Rol.Estudiante
    override fun descripcionCorta(): String = "Estudiante · $curso"
}

class Apoderado(
    email: String,
    nombre: String,
    telefono: String = "",
    fotoPath: String? = null,
    remoteId: Long? = null,
    val emailPupilo: String = ""
) : Usuario(email, nombre, telefono, fotoPath, remoteId) {
    override val rol: Rol get() = Rol.Apoderado
    override fun descripcionCorta(): String =
        if (emailPupilo.isBlank()) "Apoderado (sin pupilo asociado)" else "Apoderado de $emailPupilo"

    fun tienePupilo(): Boolean = emailPupilo.isNotBlank()
}

class Docente(
    email: String,
    nombre: String,
    telefono: String = "",
    fotoPath: String? = null,
    remoteId: Long? = null,
    val curso: String = CURSO_POR_DEFECTO
) : Usuario(email, nombre, telefono, fotoPath, remoteId) {
    override val rol: Rol get() = Rol.Docente
    override fun descripcionCorta(): String = "Docente · $curso"
    override fun saludo(): String = "Hola, profe ${primerNombre()}"
}

class Utp(
    email: String,
    nombre: String,
    telefono: String = "",
    fotoPath: String? = null,
    remoteId: Long? = null
) : Usuario(email, nombre, telefono, fotoPath, remoteId) {
    override val rol: Rol get() = Rol.Utp
    override fun descripcionCorta(): String = "Unidad Técnico Pedagógica"
}

class Administrador(
    email: String,
    nombre: String,
    telefono: String = "",
    fotoPath: String? = null,
    remoteId: Long? = null
) : Usuario(email, nombre, telefono, fotoPath, remoteId) {
    override val rol: Rol get() = Rol.Administrador
    override fun descripcionCorta(): String = "Administrador del sistema"
    override fun saludo(): String = "Panel de administración"
}

const val CURSO_POR_DEFECTO = "2° Básico A"

/** Crea el tipo de usuario correcto según el rol (patrón fábrica). */
object UsuarioFactory {
    fun crear(
        rol: Rol,
        email: String,
        nombre: String,
        telefono: String = "",
        fotoPath: String? = null,
        remoteId: Long? = null,
        curso: String = "",
        emailPupilo: String = ""
    ): Usuario = when (rol) {
        Rol.Estudiante -> Estudiante(email, nombre, telefono, fotoPath, remoteId, curso.ifBlank { CURSO_POR_DEFECTO })
        Rol.Apoderado -> Apoderado(email, nombre, telefono, fotoPath, remoteId, emailPupilo)
        Rol.Docente -> Docente(email, nombre, telefono, fotoPath, remoteId, curso.ifBlank { CURSO_POR_DEFECTO })
        Rol.Utp -> Utp(email, nombre, telefono, fotoPath, remoteId)
        Rol.Administrador -> Administrador(email, nombre, telefono, fotoPath, remoteId)
    }
}
