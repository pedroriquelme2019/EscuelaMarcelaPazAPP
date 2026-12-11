package com.example.aplic_movil_didact.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow

@Dao
abstract class EntregaDao {

    @Query("SELECT * FROM entregas ORDER BY fechaEntrega DESC")
    abstract fun observarTodas(): Flow<List<EntregaEntity>>

    @Query("SELECT * FROM entregas WHERE estudianteEmail = :email ORDER BY fechaEntrega DESC")
    abstract fun observarDeEstudiante(email: String): Flow<List<EntregaEntity>>

    @Query(
        """SELECT * FROM entregas
           WHERE estudianteEmail = :email AND asignatura = :asignatura
             AND unidadTitulo = :unidad AND tareaTitle = :tarea
           LIMIT 1"""
    )
    abstract fun observarEntrega(email: String, asignatura: String, unidad: String, tarea: String): Flow<EntregaEntity?>

    @Query(
        """SELECT * FROM entregas
           WHERE estudianteEmail = :email AND asignatura = :asignatura
             AND unidadTitulo = :unidad AND tareaTitle = :tarea
           LIMIT 1"""
    )
    abstract suspend fun buscarEntrega(email: String, asignatura: String, unidad: String, tarea: String): EntregaEntity?

    @Query("SELECT * FROM entregas")
    abstract suspend fun obtenerTodas(): List<EntregaEntity>

    @Query("SELECT * FROM entregas WHERE pendiente = 1")
    abstract suspend fun obtenerPendientes(): List<EntregaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(entrega: EntregaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarTodas(entregas: List<EntregaEntity>)

    @Query("DELETE FROM entregas WHERE id = :id")
    abstract suspend fun eliminar(id: Long)

    @Query("DELETE FROM entregas WHERE pendiente = 0")
    abstract suspend fun eliminarSincronizadas()

    /** Reemplaza las entregas ya sincronizadas por las del servidor (las pendientes se mantienen). */
    @Transaction
    open suspend fun reemplazarDesdeServidor(remotas: List<EntregaEntity>) {
        val aGuardar = FusionDatos.fusionarEntregas(obtenerTodas(), remotas)
        eliminarSincronizadas()
        if (aGuardar.isNotEmpty()) guardarTodas(aGuardar)
    }

    /** Cuando una entrega hecha sin conexión por fin se sube, se cambia el id temporal por el del servidor. */
    @Transaction
    open suspend fun reemplazarTemporal(idTemporal: Long, definitiva: EntregaEntity) {
        eliminar(idTemporal)
        guardar(definitiva)
    }
}
