package com.example.aplic_movil_didact

import android.app.Application
import com.example.aplic_movil_didact.di.AppContainer
import com.example.aplic_movil_didact.di.AppContainerAndroid

class MpazApp : Application() {

    lateinit var contenedor: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val contenedorAndroid = AppContainerAndroid(this)
        contenedorAndroid.notificadorAndroid.crearCanal()
        contenedor = contenedorAndroid
    }
}
