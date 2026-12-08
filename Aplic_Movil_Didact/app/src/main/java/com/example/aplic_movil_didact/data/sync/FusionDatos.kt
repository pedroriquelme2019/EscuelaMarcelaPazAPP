package com.example.aplic_movil_didact.data.sync

import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity

/** Qué hay que guardar y qué hay que borrar en Room después de bajar datos del servidor. */
data class ResultadoFusion<T, K>(val aGuardar: List<T>, val aEliminar: List<K>)

/**
 * Reglas para mezclar lo que llega del microservicio con lo que hay en Room.
 *
 * Idea general (almacenamiento local vs externo):
 * - El microservicio es la "fuente de verdad" (lo comparten todos los teléfonos).
 * - Room es la caché local para usar la app sin conexión.
 * - Lo que está "pendiente" en Room (cambios hechos sin conexión) NO se pisa,
 *   porque todavía hay que subirlo.
 * - Lo que es solo local (foto, hash de contraseña) se conserva.
 */
object FusionDatos {

    fun fusionarUsuarios(locales: List<UsuarioEntity>, remotos: List<UsuarioEntity>): ResultadoFusion<UsuarioEntity, String> {
        val localesPorEmail = locales.associateBy { it.email }
        val aGuardar = remotos.mapNotNull { remoto ->
            val local = localesPorEmail[remoto.email]
            when {
                local == null -> remoto
                local.pendiente -> null
                else -> remoto.copy(passwordHash = local.passwordHash, fotoPath = local.fotoPath)
            }
        }
        val emailsRemotos = remotos.map { it.email }.toSet()
        val aEliminar = locales.filter { !it.pendiente && it.email !in emailsRemotos }.map { it.email }
        return ResultadoFusion(aGuardar, aEliminar)
    }

    fun fusionarAsignaturas(locales: List<AsignaturaEntity>, remotas: List<AsignaturaEntity>): List<AsignaturaEntity> {
        val pendientes = locales.filter { it.pendiente }.map { it.id }.toSet()
        return remotas.filter { it.id !in pendientes }
    }

    fun fusionarUnidades(locales: List<UnidadEntity>, remotas: List<UnidadEntity>): List<UnidadEntity> {
        val pendientes = locales.filter { it.pendiente }.map { it.id }.toSet()
        return remotas.filter { it.id !in pendientes }
    }

    /** Las entregas que llegan del servidor reemplazan a las locales ya sincronizadas. */
    fun fusionarEntregas(locales: List<EntregaEntity>, remotas: List<EntregaEntity>): List<EntregaEntity> {
        val idsPendientes = locales.filter { it.pendiente }.map { it.id }.toSet()
        val fotoPorId = locales.associate { it.id to it.fotoPath }
        val fotoPorClave = locales.associate { claveEntrega(it) to it.fotoPath }
        return remotas
            .filter { it.id !in idsPendientes }
            .map { remota ->
                if (remota.fotoPath != null) remota
                else remota.copy(fotoPath = fotoPorId[remota.id] ?: fotoPorClave[claveEntrega(remota)])
            }
    }

    fun fusionarInformes(locales: List<InformeEntity>, remotos: List<InformeEntity>): List<InformeEntity> {
        val idsPendientes = locales.filter { it.pendiente }.map { it.id }.toSet()
        return remotos.filter { it.id !in idsPendientes }
    }

    /** Una entrega se identifica por estudiante + asignatura + unidad + tarea. */
    fun claveEntrega(e: EntregaEntity): String =
        "${e.estudianteEmail}|${e.asignatura}|${e.unidadTitulo}|${e.tareaTitle}"
}
