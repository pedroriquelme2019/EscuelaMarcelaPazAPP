package com.example.aplic_movil_didact.testutil

import com.example.aplic_movil_didact.data.local.dao.AsignaturaDao
import com.example.aplic_movil_didact.data.local.dao.EntregaDao
import com.example.aplic_movil_didact.data.local.dao.InformeDao
import com.example.aplic_movil_didact.data.local.dao.UnidadDao
import com.example.aplic_movil_didact.data.local.dao.UsuarioDao
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DAOs falsos en memoria: se comportan como Room (incluido REPLACE con el índice único
// de entregas) pero sin base de datos, así las pruebas corren en la JVM y rápido.

class FakeUsuarioDao : UsuarioDao() {
    val tabla = TablaFake<UsuarioEntity>()

    override suspend fun buscarPorEmail(email: String) = tabla.filas.firstOrNull { it.email == email }
    override fun observarPorEmail(email: String): Flow<UsuarioEntity?> = tabla.flujo.map { l -> l.firstOrNull { it.email == email } }
    override fun observarTodos(): Flow<List<UsuarioEntity>> = tabla.flujo.map { l -> l.sortedWith(compareBy({ it.rol }, { it.nombre })) }
    override fun observarPorRol(rol: String): Flow<List<UsuarioEntity>> = tabla.flujo.map { l -> l.filter { it.rol == rol }.sortedBy { it.nombre } }
    override suspend fun obtenerTodos() = tabla.filas
    override suspend fun obtenerPorRol(rol: String) = tabla.filas.filter { it.rol == rol }
    override suspend fun obtenerPendientes() = tabla.filas.filter { it.pendiente }
    override suspend fun guardar(usuario: UsuarioEntity) {
        tabla.filas = tabla.filas.filterNot { it.email == usuario.email } + usuario
    }
    override suspend fun guardarTodos(usuarios: List<UsuarioEntity>) = usuarios.forEach { guardar(it) }
    override suspend fun eliminar(email: String) {
        tabla.filas = tabla.filas.filterNot { it.email == email }
    }
    override suspend fun eliminarVarios(emails: List<String>) {
        tabla.filas = tabla.filas.filterNot { it.email in emails }
    }
    override suspend fun reemplazarDesdeServidor(remotos: List<UsuarioEntity>) =
        tabla.transaccion { super.reemplazarDesdeServidor(remotos) }
    override suspend fun reemplazarRolDesdeServidor(rol: String, remotos: List<UsuarioEntity>) =
        tabla.transaccion { super.reemplazarRolDesdeServidor(rol, remotos) }
}

class FakeAsignaturaDao : AsignaturaDao() {
    val tabla = TablaFake<AsignaturaEntity>()

    override fun observarTodas(): Flow<List<AsignaturaEntity>> = tabla.flujo.map { l -> l.sortedBy { it.id } }
    override fun observarHabilitadas(): Flow<List<AsignaturaEntity>> = tabla.flujo.map { l -> l.filter { it.habilitada }.sortedBy { it.id } }
    override suspend fun obtenerTodas() = tabla.filas
    override suspend fun obtenerPendientes() = tabla.filas.filter { it.pendiente }
    override suspend fun guardar(asignatura: AsignaturaEntity) {
        tabla.filas = tabla.filas.filterNot { it.id == asignatura.id } + asignatura
    }
    override suspend fun guardarTodas(asignaturas: List<AsignaturaEntity>) = asignaturas.forEach { guardar(it) }
    override suspend fun reemplazarDesdeServidor(remotas: List<AsignaturaEntity>) =
        tabla.transaccion { super.reemplazarDesdeServidor(remotas) }
}

class FakeUnidadDao : UnidadDao() {
    val tabla = TablaFake<UnidadEntity>()

    override fun observarDeAsignatura(asignaturaId: Int): Flow<List<UnidadEntity>> =
        tabla.flujo.map { l -> l.filter { it.asignaturaId == asignaturaId }.sortedBy { it.id } }
    override fun observarHabilitadasDeAsignatura(asignaturaId: Int): Flow<List<UnidadEntity>> =
        tabla.flujo.map { l -> l.filter { it.asignaturaId == asignaturaId && it.habilitada }.sortedBy { it.id } }
    override suspend fun obtenerTodas() = tabla.filas
    override suspend fun obtenerPendientes() = tabla.filas.filter { it.pendiente }
    override suspend fun guardar(unidad: UnidadEntity) {
        tabla.filas = tabla.filas.filterNot { it.id == unidad.id } + unidad
    }
    override suspend fun guardarTodas(unidades: List<UnidadEntity>) = unidades.forEach { guardar(it) }
    override suspend fun reemplazarDesdeServidor(remotas: List<UnidadEntity>) =
        tabla.transaccion { super.reemplazarDesdeServidor(remotas) }
}

class FakeEntregaDao : EntregaDao() {
    val tabla = TablaFake<EntregaEntity>()

    private fun EntregaEntity.esDe(email: String, asignatura: String, unidad: String, tarea: String) =
        estudianteEmail == email && this.asignatura == asignatura && unidadTitulo == unidad && tareaTitle == tarea

    override fun observarTodas(): Flow<List<EntregaEntity>> = tabla.flujo.map { l -> l.sortedByDescending { it.fechaEntrega } }
    override fun observarDeEstudiante(email: String): Flow<List<EntregaEntity>> =
        tabla.flujo.map { l -> l.filter { it.estudianteEmail == email }.sortedByDescending { it.fechaEntrega } }
    override fun observarEntrega(email: String, asignatura: String, unidad: String, tarea: String): Flow<EntregaEntity?> =
        tabla.flujo.map { l -> l.firstOrNull { it.esDe(email, asignatura, unidad, tarea) } }
    override suspend fun buscarEntrega(email: String, asignatura: String, unidad: String, tarea: String) =
        tabla.filas.firstOrNull { it.esDe(email, asignatura, unidad, tarea) }
    override suspend fun obtenerTodas() = tabla.filas
    override suspend fun obtenerPendientes() = tabla.filas.filter { it.pendiente }
    /** Como REPLACE de SQLite: borra lo que choque por id o por el índice único. */
    override suspend fun guardar(entrega: EntregaEntity) {
        val clave = FusionDatos.claveEntrega(entrega)
        tabla.filas = tabla.filas.filterNot { it.id == entrega.id || FusionDatos.claveEntrega(it) == clave } + entrega
    }
    override suspend fun guardarTodas(entregas: List<EntregaEntity>) = entregas.forEach { guardar(it) }
    override suspend fun eliminar(id: Long) {
        tabla.filas = tabla.filas.filterNot { it.id == id }
    }
    override suspend fun eliminarSincronizadas() {
        tabla.filas = tabla.filas.filter { it.pendiente }
    }
    override suspend fun reemplazarDesdeServidor(remotas: List<EntregaEntity>) =
        tabla.transaccion { super.reemplazarDesdeServidor(remotas) }
    override suspend fun reemplazarTemporal(idTemporal: Long, definitiva: EntregaEntity) =
        tabla.transaccion { super.reemplazarTemporal(idTemporal, definitiva) }
}

class FakeInformeDao : InformeDao() {
    val tabla = TablaFake<InformeEntity>()

    override fun observarTodos(): Flow<List<InformeEntity>> =
        tabla.flujo.map { l -> l.sortedWith(compareBy<InformeEntity> { it.enviado }.thenByDescending { it.fechaSolicitud }) }
    override suspend fun obtenerTodos() = tabla.filas
    override suspend fun obtenerPendientes() = tabla.filas.filter { it.pendiente }
    override suspend fun guardar(informe: InformeEntity) {
        tabla.filas = tabla.filas.filterNot { it.id == informe.id } + informe
    }
    override suspend fun guardarTodos(informes: List<InformeEntity>) = informes.forEach { guardar(it) }
    override suspend fun eliminar(id: Long) {
        tabla.filas = tabla.filas.filterNot { it.id == id }
    }
    override suspend fun eliminarSincronizados() {
        tabla.filas = tabla.filas.filter { it.pendiente }
    }
    override suspend fun reemplazarDesdeServidor(remotos: List<InformeEntity>) =
        tabla.transaccion { super.reemplazarDesdeServidor(remotos) }
    override suspend fun reemplazarTemporal(idTemporal: Long, definitivo: InformeEntity) =
        tabla.transaccion { super.reemplazarTemporal(idTemporal, definitivo) }
}
