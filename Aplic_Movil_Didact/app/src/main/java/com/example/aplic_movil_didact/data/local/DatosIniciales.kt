package com.example.aplic_movil_didact.data.local

import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.domain.model.CURSO_POR_DEFECTO
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.utils.Seguridad

/**
 * Datos con los que parte Room la primera vez (los mismos que siembran los microservicios).
 * Así la app funciona aunque el servidor no esté prendido.
 * Todas las cuentas de prueba tienen la contraseña 123456.
 */
object DatosIniciales {

    const val PASSWORD_DEMO = "123456"

    fun usuarios(): List<UsuarioEntity> = listOf(
        estudiante("ana.garcia@emp.cl", "Ana García"),
        estudiante("carlos.lopez@emp.cl", "Carlos López"),
        estudiante("maria.torres@emp.cl", "María Torres"),
        estudiante("juan.perez@emp.cl", "Juan Pérez"),
        estudiante("sofia.munoz@emp.cl", "Sofía Muñoz"),
        usuario("patricia.garcia@apoderado.cl", "Patricia García", Rol.Apoderado, emailPupilo = "ana.garcia@emp.cl"),
        usuario("profesor@docente.cl", "Profesora Carolina Rojas", Rol.Docente, curso = CURSO_POR_DEFECTO),
        usuario("utp@utp.cl", "Jefa UTP", Rol.Utp),
        usuario("admin@admin.cl", "Administrador MPAZ", Rol.Administrador)
    )

    fun asignaturas(): List<AsignaturaEntity> = listOf(
        AsignaturaEntity(1, "Lenguaje y Comunicación", "Comprensión lectora y producción de textos"),
        AsignaturaEntity(2, "Matemática", "Números, operaciones y geometría"),
        AsignaturaEntity(3, "Ciencias Naturales", "El cuerpo humano, seres vivos y el entorno"),
        AsignaturaEntity(4, "Historia y Geografía", "Chile y el mundo en el tiempo")
    )

    fun unidades(): List<UnidadEntity> = listOf(
        UnidadEntity(1, 1, "Unidad 1 · Comprensión Lectora"),
        UnidadEntity(2, 1, "Unidad 2 · Producción de Textos"),
        UnidadEntity(3, 2, "Unidad 1 · Números y Operaciones"),
        UnidadEntity(4, 2, "Unidad 2 · Geometría"),
        UnidadEntity(5, 3, "Unidad 1 · El Cuerpo Humano"),
        UnidadEntity(6, 3, "Unidad 2 · Seres Vivos"),
        UnidadEntity(7, 4, "Unidad 1 · Chile en el Tiempo"),
        UnidadEntity(8, 4, "Unidad 2 · Geografía de Chile")
    )

    private fun estudiante(email: String, nombre: String) =
        usuario(email, nombre, Rol.Estudiante, curso = CURSO_POR_DEFECTO)

    private fun usuario(
        email: String,
        nombre: String,
        rol: Rol,
        curso: String = "",
        emailPupilo: String = ""
    ) = UsuarioEntity(
        email = email,
        nombre = nombre,
        rol = rol.nombre,
        passwordHash = Seguridad.hashPassword(PASSWORD_DEMO, email),
        curso = curso,
        emailPupilo = emailPupilo
    )
}
