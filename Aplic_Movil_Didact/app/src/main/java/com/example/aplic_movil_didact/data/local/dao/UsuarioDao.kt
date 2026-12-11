package com.example.aplic_movil_didact.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.sync.FusionDatos
import kotlinx.coroutines.flow.Flow

/** Es clase abstracta (y no interfaz) para poder tener el método @Transaction con código. */
@Dao
abstract class UsuarioDao {

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    abstract suspend fun buscarPorEmail(email: String): UsuarioEntity?

    @Query("SELECT * FROM usuarios WHERE email = :email LIMIT 1")
    abstract fun observarPorEmail(email: String): Flow<UsuarioEntity?>

    @Query("SELECT * FROM usuarios ORDER BY rol ASC, nombre ASC")
    abstract fun observarTodos(): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuarios WHERE rol = :rol ORDER BY nombre ASC")
    abstract fun observarPorRol(rol: String): Flow<List<UsuarioEntity>>

    @Query("SELECT * FROM usuarios")
    abstract suspend fun obtenerTodos(): List<UsuarioEntity>

    @Query("SELECT * FROM usuarios WHERE rol = :rol")
    abstract suspend fun obtenerPorRol(rol: String): List<UsuarioEntity>

    @Query("SELECT * FROM usuarios WHERE pendiente = 1")
    abstract suspend fun obtenerPendientes(): List<UsuarioEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardar(usuario: UsuarioEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun guardarTodos(usuarios: List<UsuarioEntity>)

    @Query("DELETE FROM usuarios WHERE email = :email")
    abstract suspend fun eliminar(email: String)

    @Query("DELETE FROM usuarios WHERE email IN (:emails)")
    abstract suspend fun eliminarVarios(emails: List<String>)

    /** Reemplaza la caché con lo que mandó ms-usuarios, en una sola transacción. */
    @Transaction
    open suspend fun reemplazarDesdeServidor(remotos: List<UsuarioEntity>) {
        val fusion = FusionDatos.fusionarUsuarios(obtenerTodos(), remotos)
        if (fusion.aEliminar.isNotEmpty()) eliminarVarios(fusion.aEliminar)
        if (fusion.aGuardar.isNotEmpty()) guardarTodos(fusion.aGuardar)
    }

    /** Igual que el anterior, pero solo toca a los usuarios de un rol (cuando se pide la lista filtrada). */
    @Transaction
    open suspend fun reemplazarRolDesdeServidor(rol: String, remotos: List<UsuarioEntity>) {
        val fusion = FusionDatos.fusionarUsuarios(obtenerPorRol(rol), remotos)
        if (fusion.aEliminar.isNotEmpty()) eliminarVarios(fusion.aEliminar)
        if (fusion.aGuardar.isNotEmpty()) guardarTodos(fusion.aGuardar)
    }
}
