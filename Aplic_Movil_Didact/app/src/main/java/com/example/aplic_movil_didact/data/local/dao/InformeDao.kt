package com.example.aplic_movil_didact.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow

@Dao
abstract class InformeDao {

    @Query("SELECT * FROM informes ORDER BY enviado ASC, fechaSolicitud DESC")
    abstract fun observarTodos(): Flow<List<InformeEntity>>

    @Query("SELECT * FROM informes")
    abstract suspend fun obtenerTodos(): List<InformeEntity>

    @Query("SELECT * FROM informes WHERE pendiente = 1")
    abstract suspend fun obtenerPendientes(): List<InformeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(informe: InformeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarTodos(informes: List<InformeEntity>)

    @Query("DELETE FROM informes WHERE id = :id")
    abstract suspend fun eliminar(id: Long)

    @Query("DELETE FROM informes WHERE pendiente = 0")
    abstract suspend fun eliminarSincronizados()

    @Transaction
    open suspend fun reemplazarDesdeServidor(remotos: List<InformeEntity>) {
        val aGuardar = FusionDatos.fusionarInformes(obtenerTodos(), remotos)
        eliminarSincronizados()
        if (aGuardar.isNotEmpty()) guardarTodos(aGuardar)
    }

    @Transaction
    open suspend fun reemplazarTemporal(idTemporal: Long, definitivo: InformeEntity) {
        eliminar(idTemporal)
        guardar(definitivo)
    }
}
