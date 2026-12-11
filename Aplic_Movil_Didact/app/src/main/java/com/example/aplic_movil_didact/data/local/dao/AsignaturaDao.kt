package com.example.aplic_movil_didact.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow

@Dao
abstract class AsignaturaDao {

    @Query("SELECT * FROM asignaturas ORDER BY id ASC")
    abstract fun observarTodas(): Flow<List<AsignaturaEntity>>

    @Query("SELECT * FROM asignaturas WHERE habilitada = 1 ORDER BY id ASC")
    abstract fun observarHabilitadas(): Flow<List<AsignaturaEntity>>

    @Query("SELECT * FROM asignaturas")
    abstract suspend fun obtenerTodas(): List<AsignaturaEntity>

    @Query("SELECT * FROM asignaturas WHERE pendiente = 1")
    abstract suspend fun obtenerPendientes(): List<AsignaturaEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(asignatura: AsignaturaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarTodas(asignaturas: List<AsignaturaEntity>)

    @Transaction
    open suspend fun reemplazarDesdeServidor(remotas: List<AsignaturaEntity>) {
        val aGuardar = FusionDatos.fusionarAsignaturas(obtenerTodas(), remotas)
        if (aGuardar.isNotEmpty()) guardarTodas(aGuardar)
    }
}
