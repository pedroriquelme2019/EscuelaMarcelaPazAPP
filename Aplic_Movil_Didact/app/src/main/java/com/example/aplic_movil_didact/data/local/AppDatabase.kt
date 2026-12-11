package com.example.aplic_movil_didact.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Base de datos local (Room) = caché del teléfono.
 * Versión 5: cambió el esquema respecto a la entrega anterior (antes era la 4),
 * por eso se usa fallbackToDestructiveMigration y se vuelven a sembrar los datos.
 */
@Database(
    entities = [
        UsuarioEntity::class,
        AsignaturaEntity::class,
        UnidadEntity::class,
        EntregaEntity::class,
        InformeEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun asignaturaDao(): AsignaturaDao
    abstract fun unidadDao(): UnidadDao
    abstract fun entregaDao(): EntregaDao
    abstract fun informeDao(): InformeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mpazpro_db"
                )
<<<<<<< HEAD
                    .fallbackToDestructiveMigration(dropAllTables = true)
=======
                    .fallbackToDestructiveMigration()
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
                    .addCallback(object : Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            sembrarEnSegundoPlano()
                        }

                        override fun onDestructiveMigration(db: SupportSQLiteDatabase) {
                            super.onDestructiveMigration(db)
                            sembrarEnSegundoPlano()
                        }
                    })
                    .build()
                    .also { INSTANCE = it }
            }

        private fun sembrarEnSegundoPlano() {
            CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
                INSTANCE?.let { sembrar(it) }
            }
        }

        /** Datos iniciales (los mismos de los microservicios) para poder usar la app sin conexión. */
        private suspend fun sembrar(db: AppDatabase) {
            db.usuarioDao().guardarTodos(DatosIniciales.usuarios())
            db.asignaturaDao().guardarTodas(DatosIniciales.asignaturas())
            db.unidadDao().guardarTodas(DatosIniciales.unidades())
        }
    }
}
