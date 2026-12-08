package com.example.aplic_movil_didact.data.repository

import com.example.aplic_movil_didact.data.local.dao.AsignaturaDao
import com.example.aplic_movil_didact.data.local.dao.EntregaDao
import com.example.aplic_movil_didact.data.local.dao.InformeDao
import com.example.aplic_movil_didact.data.local.dao.UnidadDao
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.mapper.aDto
import com.example.aplic_movil_didact.data.mapper.aEntity
import com.example.aplic_movil_didact.data.remote.LlamadaApi
import com.example.aplic_movil_didact.data.remote.api.AcademicoApi
import com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest
import com.example.aplic_movil_didact.data.remote.dto.EstadoRequest
import com.example.aplic_movil_didact.data.remote.dto.RespuestaInformeRequest
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.utils.Texto
import kotlinx.coroutines.flow.Flow

/**
 * Asignaturas, unidades, entregas e informes.
 *
 * La UI SIEMPRE lee de Room (Flows). Los datos llegan a Room de dos formas:
 * 1) "refrescar": se bajan del microservicio ms-academico y reemplazan la caché.
 * 2) escrituras: se intenta mandar al microservicio; si no hay conexión se guardan
 *    en Room marcadas como "pendiente" y se suben con sincronizarPendientes().
 */
class AcademicoRepository(
    private val asignaturaDao: AsignaturaDao,
    private val unidadDao: UnidadDao,
    private val entregaDao: EntregaDao,
    private val informeDao: InformeDao,
    private val api: AcademicoApi,
    private val reloj: () -> Long = { System.currentTimeMillis() }
) {
    private var ultimoIdTemporal = 0L

    // ---------- Lectura (Room) ----------

    fun observarAsignaturas(soloHabilitadas: Boolean): Flow<List<AsignaturaEntity>> =
        if (soloHabilitadas) asignaturaDao.observarHabilitadas() else asignaturaDao.observarTodas()

    fun observarUnidades(asignaturaId: Int, soloHabilitadas: Boolean): Flow<List<UnidadEntity>> =
        if (soloHabilitadas) unidadDao.observarHabilitadasDeAsignatura(asignaturaId)
        else unidadDao.observarDeAsignatura(asignaturaId)

    fun observarEntregas(): Flow<List<EntregaEntity>> = entregaDao.observarTodas()

    fun observarEntregasDe(email: String): Flow<List<EntregaEntity>> =
        entregaDao.observarDeEstudiante(Texto.normalizarCorreo(email))

    fun observarEntrega(email: String, asignatura: String, unidad: String, tarea: String): Flow<EntregaEntity?> =
        entregaDao.observarEntrega(Texto.normalizarCorreo(email), asignatura, unidad, tarea)

    fun observarInformes(): Flow<List<InformeEntity>> = informeDao.observarTodos()

    // ---------- Refrescar desde el microservicio ----------

    suspend fun refrescarContenido(): Resultado<Unit> = capturar {
        val asignaturas = LlamadaApi.ejecutar { api.asignaturas() }
        val unidades = LlamadaApi.ejecutar { api.unidades() }
        asignaturaDao.reemplazarDesdeServidor(asignaturas.map { it.aEntity() })
        unidadDao.reemplazarDesdeServidor(unidades.map { it.aEntity() })
    }

    /** El estudiante solo baja SUS entregas; docente y UTP bajan todas (email = null). */
    suspend fun refrescarEntregas(emailEstudiante: String? = null): Resultado<Unit> = capturar {
        val remotas = LlamadaApi.ejecutar { api.entregas(emailEstudiante?.let { Texto.normalizarCorreo(it) }) }
        entregaDao.reemplazarDesdeServidor(
            remotas.filter { it.id != null }.map { it.aEntity(ahora = reloj()) }
        )
    }

    suspend fun refrescarInformes(): Resultado<Unit> = capturar {
        val remotos = LlamadaApi.ejecutar { api.informes() }
        informeDao.reemplazarDesdeServidor(remotos.filter { it.id != null }.map { it.aEntity(reloj()) })
    }

    /** Sube lo pendiente y después baja todo de nuevo. Devuelve cuántos cambios pendientes se subieron. */
    suspend fun sincronizarTodo(emailEstudiante: String? = null): Resultado<Int> {
        val subidos = sincronizarPendientes()
        if (subidos is Resultado.Error) return subidos
        val pasos = listOf(
            refrescarContenido(),
            refrescarEntregas(emailEstudiante),
            refrescarInformes()
        )
        pasos.firstOrNull { it is Resultado.Error }?.let { return it as Resultado.Error }
        return subidos
    }

    // ---------- Sincronización de pendientes ----------

    suspend fun sincronizarPendientes(): Resultado<Int> = capturar {
        var subidos = 0
        for (asignatura in asignaturaDao.obtenerPendientes()) {
            LlamadaApi.ejecutar { api.cambiarEstadoAsignatura(asignatura.id, EstadoRequest(asignatura.habilitada)) }
            asignaturaDao.guardar(asignatura.copy(pendiente = false))
            subidos++
        }
        for (unidad in unidadDao.obtenerPendientes()) {
            LlamadaApi.ejecutar { api.cambiarEstadoUnidad(unidad.id, EstadoRequest(unidad.habilitada)) }
            unidadDao.guardar(unidad.copy(pendiente = false))
            subidos++
        }
        for (entrega in entregaDao.obtenerPendientes()) {
            if (subirEntrega(entrega)) subidos++
        }
        for (informe in informeDao.obtenerPendientes()) {
            if (subirInforme(informe)) subidos++
        }
        subidos
    }

    private suspend fun subirEntrega(entrega: EntregaEntity): Boolean =
        try {
            if (entrega.id < 0) {
                // nunca llegó al servidor: se crea y se cambia el id temporal por el real
                val creada = LlamadaApi.ejecutar { api.crearEntrega(entrega.aDto()) }
                entregaDao.reemplazarTemporal(entrega.id, creada.aEntity(fotoPath = entrega.fotoPath, ahora = reloj()))
                true
            } else {
                val nota = entrega.calificacion
                if (nota == null) {
                    entregaDao.guardar(entrega.copy(pendiente = false))
                    false
                } else {
                    LlamadaApi.ejecutar { api.calificar(entrega.id, CalificacionRequest(Notas.aDouble(nota), entrega.observacion)) }
                    entregaDao.guardar(entrega.copy(pendiente = false))
                    true
                }
            }
        } catch (e: AppException.Conflicto) {
            // el servidor ya tenía esa entrega (ej: se subió desde otro teléfono): manda el servidor
            entregaDao.eliminar(entrega.id)
            false
        } catch (e: AppException.NoEncontrado) {
            entregaDao.eliminar(entrega.id)
            false
        }

    private suspend fun subirInforme(informe: InformeEntity): Boolean =
        try {
            if (informe.id < 0) {
                val creado = LlamadaApi.ejecutar { api.crearInforme(informe.aDto()) }
                informeDao.reemplazarTemporal(informe.id, creado.aEntity(reloj()))
            } else {
                LlamadaApi.ejecutar {
                    api.responderInforme(
                        informe.id,
                        RespuestaInformeRequest(informe.contenido.orEmpty(), informe.respondidoPor.orEmpty())
                    )
                }
                informeDao.guardar(informe.copy(pendiente = false))
            }
            true
        } catch (e: AppException.NoEncontrado) {
            informeDao.eliminar(informe.id)
            false
        }

    // ---------- Asignaturas / unidades (UTP) ----------

    suspend fun cambiarEstadoAsignatura(asignatura: AsignaturaEntity): Resultado<AsignaturaEntity> {
        val nueva = asignatura.copy(habilitada = !asignatura.habilitada, pendiente = true)
        asignaturaDao.guardar(nueva) // cambio optimista: la pantalla se actualiza al tiro
        return try {
            LlamadaApi.ejecutar { api.cambiarEstadoAsignatura(asignatura.id, EstadoRequest(nueva.habilitada)) }
            val sincronizada = nueva.copy(pendiente = false)
            asignaturaDao.guardar(sincronizada)
            Resultado.Exito(sincronizada, if (sincronizada.habilitada) "Asignatura habilitada" else "Asignatura deshabilitada")
        } catch (e: AppException.SinConexion) {
            Resultado.Exito(nueva, MENSAJE_PENDIENTE)
        } catch (e: AppException) {
            asignaturaDao.guardar(asignatura) // el servidor lo rechazó: se deshace
            Resultado.Error(e)
        }
    }

    suspend fun cambiarEstadoUnidad(unidad: UnidadEntity): Resultado<UnidadEntity> {
        val nueva = unidad.copy(habilitada = !unidad.habilitada, pendiente = true)
        unidadDao.guardar(nueva)
        return try {
            LlamadaApi.ejecutar { api.cambiarEstadoUnidad(unidad.id, EstadoRequest(nueva.habilitada)) }
            val sincronizada = nueva.copy(pendiente = false)
            unidadDao.guardar(sincronizada)
            Resultado.Exito(sincronizada, if (sincronizada.habilitada) "Unidad habilitada" else "Unidad deshabilitada")
        } catch (e: AppException.SinConexion) {
            Resultado.Exito(nueva, MENSAJE_PENDIENTE)
        } catch (e: AppException) {
            unidadDao.guardar(unidad)
            Resultado.Error(e)
        }
    }

    // ---------- Entregas ----------

    /** Regla de negocio: una tarea se entrega UNA sola vez (se revisa en Room y en el servidor). */
    suspend fun entregarTarea(
        estudianteEmail: String,
        estudianteNombre: String,
        asignatura: String,
        unidadTitulo: String,
        tareaTitle: String,
        respuestaTexto: String,
        nombreArchivo: String?,
        fotoPath: String?
    ): Resultado<EntregaEntity> {
        val email = Texto.normalizarCorreo(estudianteEmail)
        if (entregaDao.buscarEntrega(email, asignatura, unidadTitulo, tareaTitle) != null) {
            return Resultado.Error(AppException.Conflicto(MENSAJE_YA_ENTREGADA))
        }
        val borrador = EntregaEntity(
            id = nuevoIdTemporal(),
            estudianteEmail = email,
            estudianteNombre = estudianteNombre,
            asignatura = asignatura,
            unidadTitulo = unidadTitulo,
            tareaTitle = tareaTitle,
            respuestaTexto = respuestaTexto.trim(),
            nombreArchivo = nombreArchivo,
            fotoPath = fotoPath,
            fechaEntrega = reloj(),
            pendiente = true
        )
        return try {
            val creada = LlamadaApi.ejecutar { api.crearEntrega(borrador.aDto()) }
            val entity = creada.aEntity(fotoPath = fotoPath, ahora = reloj())
            entregaDao.guardar(entity)
            Resultado.Exito(entity, "¡Tarea entregada!")
        } catch (e: AppException.SinConexion) {
            entregaDao.guardar(borrador)
            Resultado.Exito(borrador, MENSAJE_PENDIENTE)
        } catch (e: AppException.Conflicto) {
            Resultado.Error(AppException.Conflicto(MENSAJE_YA_ENTREGADA))
        } catch (e: AppException) {
            Resultado.Error(e)
        }
    }

    suspend fun calificar(entrega: EntregaEntity, nota: Float, observacion: String): Resultado<EntregaEntity> {
        val calificada = entrega.copy(
            calificacion = nota,
            observacion = observacion.trim().ifBlank { null },
            calificada = true,
            pendiente = true
        )
        entregaDao.guardar(calificada)
        // si la entrega todavía no está en el servidor, se sube completa (con nota) al sincronizar
        if (entrega.id < 0) return Resultado.Exito(calificada, MENSAJE_PENDIENTE)
        return try {
            LlamadaApi.ejecutar { api.calificar(entrega.id, CalificacionRequest(Notas.aDouble(nota), calificada.observacion)) }
            val sincronizada = calificada.copy(pendiente = false)
            entregaDao.guardar(sincronizada)
            Resultado.Exito(sincronizada, "Nota guardada")
        } catch (e: AppException.SinConexion) {
            Resultado.Exito(calificada, MENSAJE_PENDIENTE)
        } catch (e: AppException) {
            entregaDao.guardar(entrega)
            Resultado.Error(e)
        }
    }

    /** "Devolver" = el docente elimina la entrega para que el estudiante la pueda hacer de nuevo (DELETE). */
    suspend fun devolverEntrega(entrega: EntregaEntity): Resultado<Unit> {
        if (entrega.id < 0) {
            entregaDao.eliminar(entrega.id)
            return Resultado.Exito(Unit, MENSAJE_DEVUELTA)
        }
        return capturar(MENSAJE_DEVUELTA) {
            try {
                LlamadaApi.ejecutarSinCuerpo { api.eliminarEntrega(entrega.id) }
            } catch (e: AppException.NoEncontrado) {
                // ya no estaba en el servidor
            }
            entregaDao.eliminar(entrega.id)
        }
    }

    // ---------- Informes ----------

    suspend fun solicitarInforme(asignatura: String, indicaciones: String, solicitadoPor: String): Resultado<InformeEntity> {
        val borrador = InformeEntity(
            id = nuevoIdTemporal(),
            asignatura = asignatura,
            indicaciones = indicaciones.trim(),
            solicitadoPor = solicitadoPor,
            fechaSolicitud = reloj(),
            pendiente = true
        )
        return try {
            val creado = LlamadaApi.ejecutar { api.crearInforme(borrador.aDto()) }.aEntity(reloj())
            informeDao.guardar(creado)
            Resultado.Exito(creado, "Informe solicitado al docente")
        } catch (e: AppException.SinConexion) {
            informeDao.guardar(borrador)
            Resultado.Exito(borrador, MENSAJE_PENDIENTE)
        } catch (e: AppException) {
            Resultado.Error(e)
        }
    }

    suspend fun responderInforme(informe: InformeEntity, contenido: String, respondidoPor: String): Resultado<InformeEntity> {
        val respondido = informe.copy(
            contenido = contenido.trim(),
            respondidoPor = respondidoPor,
            fechaRespuesta = reloj(),
            enviado = true,
            pendiente = true
        )
        informeDao.guardar(respondido)
        if (informe.id < 0) return Resultado.Exito(respondido, MENSAJE_PENDIENTE)
        return try {
            val remoto = LlamadaApi.ejecutar {
                api.responderInforme(informe.id, RespuestaInformeRequest(respondido.contenido.orEmpty(), respondidoPor))
            }.aEntity(reloj())
            informeDao.guardar(remoto)
            Resultado.Exito(remoto, "Informe enviado a UTP")
        } catch (e: AppException.SinConexion) {
            Resultado.Exito(respondido, MENSAJE_PENDIENTE)
        } catch (e: AppException) {
            informeDao.guardar(informe)
            Resultado.Error(e)
        }
    }

    /** UTP puede cancelar una solicitud mientras el docente no la responda. */
    suspend fun eliminarInforme(informe: InformeEntity): Resultado<Unit> {
        if (informe.enviado) {
            return Resultado.Error(AppException.Conflicto("No se puede eliminar un informe que ya fue respondido"))
        }
        if (informe.id < 0) {
            informeDao.eliminar(informe.id)
            return Resultado.Exito(Unit, "Solicitud eliminada")
        }
        return capturar("Solicitud eliminada") {
            try {
                LlamadaApi.ejecutarSinCuerpo { api.eliminarInforme(informe.id) }
            } catch (e: AppException.NoEncontrado) {
                // ya no estaba en el servidor
            }
            informeDao.eliminar(informe.id)
        }
    }

    // ---------- Estado del servidor ----------

    suspend fun servidorDisponible(): Boolean =
        try {
            LlamadaApi.ejecutar { api.salud() }
            true
        } catch (e: AppException) {
            false
        }

    /** Ids negativos y distintos para lo que se guarda sin conexión. */
    private fun nuevoIdTemporal(): Long {
        val candidato = -reloj()
        ultimoIdTemporal = if (candidato < ultimoIdTemporal) candidato else ultimoIdTemporal - 1
        return ultimoIdTemporal
    }

    companion object {
        const val MENSAJE_YA_ENTREGADA = "Esta tarea ya estaba entregada, no se puede volver a subir."
        const val MENSAJE_DEVUELTA = "Entrega devuelta: el estudiante puede enviarla de nuevo."
    }
}
