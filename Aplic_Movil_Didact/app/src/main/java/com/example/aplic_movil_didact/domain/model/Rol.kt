package com.example.aplic_movil_didact.domain.model

/**
 * Roles de la app (5 roles, la pauta pide mínimo 4).
 *
 * Es una clase sellada: cada rol es un objeto que HEREDA de Rol y
 * sobrescribe sus permisos y pestañas (polimorfismo). Así, para saber
 * qué ve cada usuario basta con usuario.rol.pestanas, sin if/else por todos lados.
 *
 * El rol se saca del dominio del correo y además se guarda como atributo del
 * usuario en la BD (se verifican las dos cosas al iniciar sesión).
 */
sealed class Rol(
    val nombre: String,
    val dominio: String,
    val descripcion: String
) {
    abstract val permisos: Set<Permiso>
    abstract val pestanas: List<Pestana>

    /** Solo estudiantes y apoderados pueden crear su cuenta solos; el resto lo crea el administrador. */
    open val puedeAutoRegistrarse: Boolean get() = false

    fun tiene(permiso: Permiso): Boolean = permiso in permisos

    data object Estudiante : Rol("Estudiante", "@emp.cl", "Entrega tareas y revisa sus notas") {
        override val permisos = setOf(Permiso.VER_ASIGNATURAS, Permiso.ENTREGAR_TAREAS, Permiso.VER_MIS_NOTAS)
        override val pestanas = listOf(Pestana.INICIO, Pestana.MIS_NOTAS, Pestana.AJUSTES)
        override val puedeAutoRegistrarse: Boolean get() = true
    }

    data object Apoderado : Rol("Apoderado", "@apoderado.cl", "Sigue las notas y entregas de su pupilo") {
        override val permisos = setOf(Permiso.VER_NOTAS_PUPILO)
        override val pestanas = listOf(Pestana.PUPILO, Pestana.AJUSTES)
        override val puedeAutoRegistrarse: Boolean get() = true
    }

    data object Docente : Rol("Docente", "@docente.cl", "Revisa, califica y devuelve entregas") {
        override val permisos = setOf(
            Permiso.VER_ASIGNATURAS, Permiso.REVISAR_ENTREGAS, Permiso.CALIFICAR,
            Permiso.DEVOLVER_ENTREGAS, Permiso.VER_AVANCES, Permiso.RESPONDER_INFORMES
        )
        override val pestanas = listOf(Pestana.INICIO, Pestana.AVANCES, Pestana.INFORMES, Pestana.AJUSTES)
    }

    data object Utp : Rol("UTP", "@utp.cl", "Habilita contenidos y solicita informes pedagógicos") {
        override val permisos = setOf(
            Permiso.VER_ASIGNATURAS, Permiso.VER_AVANCES,
            Permiso.SOLICITAR_INFORMES, Permiso.HABILITAR_CONTENIDO
        )
        override val pestanas = listOf(Pestana.INICIO, Pestana.AVANCES, Pestana.INFORMES, Pestana.AJUSTES)
    }

    data object Administrador : Rol("Administrador", "@admin.cl", "Gestiona las cuentas de la escuela") {
        override val permisos = setOf(Permiso.GESTIONAR_USUARIOS)
        override val pestanas = listOf(Pestana.USUARIOS, Pestana.AJUSTES)
    }

    companion object {
        /** Es función (y no val) para no tener problemas de inicialización con los objetos de arriba. */
        fun todos(): List<Rol> = listOf(Estudiante, Apoderado, Docente, Utp, Administrador)

        fun desdeNombre(nombre: String?): Rol? =
            todos().firstOrNull { it.nombre.equals(nombre?.trim(), ignoreCase = true) }

        /** Devuelve el rol según el dominio del correo, o null si el dominio no es del colegio. */
        fun desdeCorreo(email: String): Rol? {
            val correo = email.trim().lowercase()
            return todos().firstOrNull { correo.endsWith(it.dominio) }
        }

        fun dominiosValidos(): String = todos().joinToString(", ") { it.dominio }

        fun dominiosAutoRegistro(): String = todos().filter { it.puedeAutoRegistrarse }.joinToString(" o ") { it.dominio }
    }
}
