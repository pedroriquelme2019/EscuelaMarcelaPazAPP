package com.example.aplic_movil_didact.data.remote

import com.example.aplic_movil_didact.data.remote.dto.ErrorDto
import com.example.aplic_movil_didact.domain.error.AppException
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.Response
import java.io.IOException

/**
 * Ejecuta una llamada Retrofit y transforma los errores en AppException:
 * - Sin red / servidor apagado (IOException) -> SinConexion
 * - Códigos HTTP 4xx/5xx -> la excepción que corresponde, con el mensaje que mandó el microservicio
 */
object LlamadaApi {

    private val gson = Gson()

    /** Para llamadas que devuelven un cuerpo (GET, POST, PUT). */
    suspend fun <T> ejecutar(llamada: suspend () -> Response<T>): T {
        val respuesta = enviar(llamada)
        if (!respuesta.isSuccessful) throw errorDesde(respuesta)
        return respuesta.body() ?: throw AppException.Desconocido("El servidor respondió sin datos")
    }

    /** Para llamadas sin cuerpo en la respuesta (DELETE responde 204). */
    suspend fun ejecutarSinCuerpo(llamada: suspend () -> Response<Unit>) {
        val respuesta = enviar(llamada)
        if (!respuesta.isSuccessful) throw errorDesde(respuesta)
    }

    private suspend fun <T> enviar(llamada: suspend () -> Response<T>): Response<T> =
        try {
            llamada()
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            throw AppException.SinConexion()
        } catch (e: AppException) {
            throw e
        } catch (e: Exception) {
            throw AppException.Desconocido(e.message ?: "Error al leer la respuesta del servidor")
        }

    private fun <T> errorDesde(respuesta: Response<T>): AppException {
        val mensaje = try {
            respuesta.errorBody()?.string()?.let { leerMensaje(it) }
        } catch (e: Exception) {
            null
        }
        return errorPorCodigo(respuesta.code(), mensaje)
    }

    fun leerMensaje(json: String): String? =
        try {
            gson.fromJson(json, ErrorDto::class.java)?.mensaje?.takeIf { it.isNotBlank() }
        } catch (e: Exception) {
            null
        }

    fun errorPorCodigo(codigo: Int, mensaje: String?): AppException = when (codigo) {
        400, 422 -> AppException.DatosInvalidos(mensaje ?: "Datos inválidos")
        401 -> AppException.CredencialesInvalidas(mensaje ?: "Correo o contraseña incorrectos")
        403 -> AppException.SinPermiso(mensaje ?: "No tienes permiso para hacer esto")
        404 -> AppException.NoEncontrado(mensaje ?: "No se encontró lo que buscabas")
        409 -> AppException.Conflicto(mensaje ?: "El registro ya existe")
        else -> AppException.Servidor(codigo, mensaje ?: "Error del servidor ($codigo)")
    }
}
