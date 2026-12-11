package com.example.aplic_movil_didact.data.remote.api

import com.example.aplic_movil_didact.data.remote.dto.FeriadosResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

/** API externa pública de feriados de Chile (Boostr). No tiene nada que ver con los microservicios propios. */
interface FeriadosApi {
    @GET("holidays/{anio}.json")
    suspend fun feriados(@Path("anio") anio: Int): FeriadosResponseDto
}
