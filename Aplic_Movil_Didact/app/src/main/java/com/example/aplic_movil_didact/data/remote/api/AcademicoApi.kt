package com.example.aplic_movil_didact.data.remote.api

import com.example.aplic_movil_didact.data.remote.dto.AsignaturaDto
import com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.EstadoRequest
import com.example.aplic_movil_didact.data.remote.dto.InformeDto
import com.example.aplic_movil_didact.data.remote.dto.RespuestaInformeRequest
import com.example.aplic_movil_didact.data.remote.dto.SaludDto
import com.example.aplic_movil_didact.data.remote.dto.UnidadDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints del microservicio propio ms-academico (Spring Boot, puerto 8082). */
interface AcademicoApi {

    @GET("api/salud")
    suspend fun salud(): Response<SaludDto>

    @GET("api/asignaturas")
    suspend fun asignaturas(): Response<List<AsignaturaDto>>

    @PUT("api/asignaturas/{id}/estado")
    suspend fun cambiarEstadoAsignatura(@Path("id") id: Int, @Body body: EstadoRequest): Response<AsignaturaDto>

    @GET("api/unidades")
    suspend fun unidades(): Response<List<UnidadDto>>

    @PUT("api/unidades/{id}/estado")
    suspend fun cambiarEstadoUnidad(@Path("id") id: Int, @Body body: EstadoRequest): Response<UnidadDto>

    @GET("api/entregas")
    suspend fun entregas(@Query("email") email: String? = null): Response<List<EntregaDto>>

    @POST("api/entregas")
    suspend fun crearEntrega(@Body body: EntregaDto): Response<EntregaDto>

    @PUT("api/entregas/{id}/calificacion")
    suspend fun calificar(@Path("id") id: Long, @Body body: CalificacionRequest): Response<EntregaDto>

    @DELETE("api/entregas/{id}")
    suspend fun eliminarEntrega(@Path("id") id: Long): Response<Unit>

    @GET("api/informes")
    suspend fun informes(): Response<List<InformeDto>>

    @POST("api/informes")
    suspend fun crearInforme(@Body body: InformeDto): Response<InformeDto>

    @PUT("api/informes/{id}/respuesta")
    suspend fun responderInforme(@Path("id") id: Long, @Body body: RespuestaInformeRequest): Response<InformeDto>

    @DELETE("api/informes/{id}")
    suspend fun eliminarInforme(@Path("id") id: Long): Response<Unit>
}
