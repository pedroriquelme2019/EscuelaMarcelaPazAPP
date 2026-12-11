package com.example.aplic_movil_didact.testutil

import com.example.aplic_movil_didact.data.local.DatosIniciales
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.mapper.aDominio
import com.example.aplic_movil_didact.data.remote.dto.AsignaturaDto
import com.example.aplic_movil_didact.data.remote.dto.UnidadDto
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.FeriadosRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario

/**
 * Arma todo lo que necesita una prueba: DAOs y APIs falsos, repositorios reales,
 * sesión, notificador y vibrador falsos. Así cada test parte "desde cero".
 */
class Entorno {
    val usuarioDao = FakeUsuarioDao()
    val asignaturaDao = FakeAsignaturaDao()
    val unidadDao = FakeUnidadDao()
    val entregaDao = FakeEntregaDao()
    val informeDao = FakeInformeDao()

    val usuariosApi = FakeUsuariosApi()
    val academicoApi = FakeAcademicoApi()
    val feriadosApi = FakeFeriadosApi()

    val sesion = SesionManager()
    val notificador = FakeNotificador()
    val vibrador = FakeVibrador()
    var ahora = 1_800_000_000_000L

    val usuarioRepo = UsuarioRepository(usuarioDao, usuariosApi, sesion)
    val academicoRepo = AcademicoRepository(asignaturaDao, unidadDao, entregaDao, informeDao, academicoApi) { ahora }
    val feriadosRepo = FeriadosRepository(feriadosApi) { 2026 }

    /** Deja Room y los "servidores" con los mismos datos iniciales que la app real. */
    suspend fun sembrar(): Entorno {
        usuarioDao.guardarTodos(DatosIniciales.usuarios())
        asignaturaDao.guardarTodas(DatosIniciales.asignaturas())
        unidadDao.guardarTodas(DatosIniciales.unidades())
        DatosIniciales.usuarios().forEach {
            usuariosApi.agregar(it.nombre, it.email, Rol.desdeNombre(it.rol)!!, DatosIniciales.PASSWORD_DEMO, it.emailPupilo.ifBlank { null })
        }
        DatosIniciales.asignaturas().forEach { academicoApi.asignaturas.add(AsignaturaDto(it.id, it.nombre, it.descripcion, it.habilitada)) }
        DatosIniciales.unidades().forEach { academicoApi.unidades.add(UnidadDto(it.id, it.asignaturaId, it.titulo, it.habilitada)) }
        return this
    }

    /** Inicia sesión directo (sin pasar por el login) con un usuario sembrado. */
    suspend fun entrarComo(email: String): Usuario {
        val usuario = usuarioDao.buscarPorEmail(email)!!.aDominio()!!
        sesion.iniciar(usuario)
        return usuario
    }

    fun apagarServidores() {
        usuariosApi.caido = true
        academicoApi.caido = true
    }

    fun prenderServidores() {
        usuariosApi.caido = false
        academicoApi.caido = false
    }
}

/** Entrega de prueba con valores por defecto razonables. */
fun entrega(
    id: Long,
    email: String = "ana.garcia@emp.cl",
    nombre: String = "Ana García",
    asignatura: String = "Matemática",
    unidad: String = "Unidad 1 · Números y Operaciones",
    tarea: String = "Tarea 1",
    nota: Float? = null,
    pendiente: Boolean = false,
    fecha: Long = 1000L
) = EntregaEntity(
    id = id,
    estudianteEmail = email,
    estudianteNombre = nombre,
    asignatura = asignatura,
    unidadTitulo = unidad,
    tareaTitle = tarea,
    respuestaTexto = "Mi respuesta",
    fechaEntrega = fecha,
    calificacion = nota,
    observacion = if (nota != null) "Bien" else null,
    calificada = nota != null,
    pendiente = pendiente
)
