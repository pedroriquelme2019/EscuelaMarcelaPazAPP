package com.example.aplic_movil_didact.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow

@Dao
abstract class UnidadDao {

    @Query("SELECT * FROM unidades WHERE asignaturaId = :asignaturaId ORDER BY id ASC")
    abstract fun observarDeAsignatura(asignaturaId: Int): Flow<List<UnidadEntity>>

    @Query("SELECT * FROM unidades WHERE asignaturaId = :asignaturaId AND habilitada = 1 ORDER BY id ASC")
    abstract fun observarHabilitadasDeAsignatura(asignaturaId: Int): Flow<List<UnidadEntity>>

    @Query("SELECT * FROM unidades")
    abstract suspend fun obtenerTodas(): List<UnidadEntity>

    @Query("SELECT * FROM unidades WHERE pendiente = 1")
    abstract suspend fun obtenerPendientes(): List<UnidadEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(unidad: UnidadEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarTodas(unidades: List<UnidadEntity>)

    @Transaction
    open suspend fun reemplazarDesdeServidor(remotas: List<UnidadEntity>) {
        val aGuardar = FusionDatos.fusionarUnidades(obtenerTodas(), remotas)
        if (aGuardar.isNotEmpty()) guardarTodas(aGuardar)
    }
}
