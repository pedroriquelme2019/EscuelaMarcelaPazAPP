package com.example.aplic_movil_didact.di

import android.content.Context
import com.example.aplic_movil_didact.data.local.AppDatabase
import com.example.aplic_movil_didact.data.remote.ApiFactory
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.FeriadosRepository
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.device.NotificadorAndroid
import com.example.aplic_movil_didact.device.VibradorAndroid
import com.example.aplic_movil_didact.domain.recursos.Notificador
import com.example.aplic_movil_didact.domain.recursos.Vibrador

/**
 * "Contenedor" de dependencias (inyección manual, sin Hilt).
 * Crea UNA sola vez la base de datos, los clientes Retrofit y los repositorios,
 * y se los pasa a los ViewModels por constructor.
 */
interface AppContainer {
    val sesion: SesionManager
    val usuarioRepository: UsuarioRepository
    val academicoRepository: AcademicoRepository
    val feriadosRepository: FeriadosRepository
    val notificador: Notificador
    val vibrador: Vibrador
}

class AppContainerAndroid(context: Context) : AppContainer {

    private val appContext: Context = context.applicationContext
    private val db: AppDatabase by lazy { AppDatabase.getDatabase(appContext) }

    override val sesion: SesionManager = SesionManager()

    override val usuarioRepository: UsuarioRepository by lazy {
        UsuarioRepository(db.usuarioDao(), ApiFactory.usuariosApi, sesion)
    }

    override val academicoRepository: AcademicoRepository by lazy {
        AcademicoRepository(db.asignaturaDao(), db.unidadDao(), db.entregaDao(), db.informeDao(), ApiFactory.academicoApi)
    }

    override val feriadosRepository: FeriadosRepository by lazy { FeriadosRepository(ApiFactory.feriadosApi) }

    val notificadorAndroid: NotificadorAndroid by lazy { NotificadorAndroid(appContext) }

    override val notificador: Notificador get() = notificadorAndroid

    override val vibrador: Vibrador by lazy { VibradorAndroid(appContext) }
}
