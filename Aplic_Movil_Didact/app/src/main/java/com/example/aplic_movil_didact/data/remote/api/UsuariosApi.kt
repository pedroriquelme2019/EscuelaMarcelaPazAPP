package com.example.aplic_movil_didact.data.remote.api

import com.example.aplic_movil_didact.data.remote.dto.CambioPasswordRequest
import com.example.aplic_movil_didact.data.remote.dto.LoginRequest
import com.example.aplic_movil_didact.data.remote.dto.MensajeDto
import com.example.aplic_movil_didact.data.remote.dto.RecuperarRequest
import com.example.aplic_movil_didact.data.remote.dto.RecuperarResponse
import com.example.aplic_movil_didact.data.remote.dto.RegistroRequest
import com.example.aplic_movil_didact.data.remote.dto.RestablecerRequest
import com.example.aplic_movil_didact.data.remote.dto.SaludDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/** Endpoints del microservicio propio ms-usuarios (Spring Boot, puerto 8081). */
interface UsuariosApi {

    @GET("api/salud")
    suspend fun salud(): Response<SaludDto>

    @POST("api/auth/login")
    suspend fun login(@Body body: LoginRequest): Response<UsuarioDto>

    @POST("api/auth/registro")
    suspend fun registrar(@Body body: RegistroRequest): Response<UsuarioDto>

    @POST("api/auth/recuperar")
    suspend fun recuperar(@Body body: RecuperarRequest): Response<RecuperarResponse>

    @POST("api/auth/restablecer")
    suspend fun restablecer(@Body body: RestablecerRequest): Response<MensajeDto>

    @GET("api/usuarios")
    suspend fun listar(@Query("rol") rol: String? = null): Response<List<UsuarioDto>>

    @GET("api/usuarios/buscar")
    suspend fun buscarPorEmail(@Query("email") email: String): Response<UsuarioDto>

    @POST("api/usuarios")
    suspend fun crear(@Body body: UsuarioRequest): Response<UsuarioDto>

    @PUT("api/usuarios/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body body: UsuarioRequest): Response<UsuarioDto>

    @DELETE("api/usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>

    @PUT("api/usuarios/{id}/password")
    suspend fun cambiarPassword(@Path("id") id: Long, @Body body: CambioPasswordRequest): Response<MensajeDto>
}
