package com.example.aplic_movil_didact.data.remote

import com.example.aplic_movil_didact.BuildConfig
import com.example.aplic_movil_didact.data.remote.api.AcademicoApi
import com.example.aplic_movil_didact.data.remote.api.FeriadosApi
import com.example.aplic_movil_didact.data.remote.api.UsuariosApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Crea los clientes Retrofit. Las URLs vienen de build.gradle.kts (BuildConfig):
 * - MS_USUARIOS_URL   -> microservicio propio ms-usuarios (8081)
 * - MS_ACADEMICO_URL  -> microservicio propio ms-academico (8082)
 * - API_FERIADOS_URL  -> API externa pública Boostr
 * En el emulador, 10.0.2.2 es el "localhost" del computador.
 */
object ApiFactory {

    private val logging = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val cliente: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(5, TimeUnit.SECONDS) // corto: si el servidor no está, se pasa rápido a modo sin conexión
            .readTimeout(10, TimeUnit.SECONDS)
            .writeTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    private fun retrofit(baseUrl: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val usuariosApi: UsuariosApi by lazy { retrofit(BuildConfig.MS_USUARIOS_URL).create(UsuariosApi::class.java) }

    val academicoApi: AcademicoApi by lazy { retrofit(BuildConfig.MS_ACADEMICO_URL).create(AcademicoApi::class.java) }

    val feriadosApi: FeriadosApi by lazy { retrofit(BuildConfig.API_FERIADOS_URL).create(FeriadosApi::class.java) }
}
