package com.example.aplic_movil_didact.data.repository

import com.example.aplic_movil_didact.data.remote.api.FeriadosApi
import com.example.aplic_movil_didact.data.remote.dto.FeriadoDto
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Feriado
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.utils.CalendarioUtils
import com.example.aplic_movil_didact.utils.LOCALE_CL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.io.IOException
import java.util.Calendar

/**
 * API externa de feriados (Boostr). Los datos quedan SOLO en memoria:
 * no se mezclan con Room ni con los microservicios propios (lo pide la pauta).
 * Se piden el año actual y el siguiente porque en diciembre ya se mira enero.
 */
class FeriadosRepository(
    private val api: FeriadosApi,
    private val anioActual: () -> Int = { Calendar.getInstance().get(Calendar.YEAR) }
) {
    private var cache: List<Feriado>? = null

    suspend fun obtenerFeriados(forzar: Boolean = false): Resultado<List<Feriado>> {
        val guardados = cache
        if (!forzar && guardados != null) return Resultado.Exito(guardados)
        return try {
            val anio = anioActual()
            val lista = coroutineScope {
                listOf(anio, anio + 1)
                    .map { a -> async { api.feriados(a).data.orEmpty() } }
                    .awaitAll()
                    .flatten()
            }
                .mapNotNull { aFeriado(it) }
                .distinctBy { it.clave to it.titulo }
                .sortedBy { it.clave }
            cache = lista
            Resultado.Exito(lista)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Resultado.Error(AppException.SinConexion("No se pudo consultar la API de feriados (revisa el internet)"))
        } catch (e: Exception) {
            Resultado.Error(AppException.Desconocido("La API de feriados respondió algo inesperado"))
        }
    }

    companion object {
        /** Pasa el DTO de la API al modelo del calendario. Devuelve null si la fecha no se puede leer. */
        fun aFeriado(dto: FeriadoDto): Feriado? {
            if (dto.title.isBlank()) return null
            val clave = CalendarioUtils.claveDeTexto(dto.date) ?: return null
            val detalle = when {
                !dto.extra.isNullOrBlank() -> dto.extra
                dto.inalienable -> "Feriado irrenunciable"
                !dto.type.isNullOrBlank() -> "Feriado ${dto.type.lowercase(LOCALE_CL)}"
                else -> ""
            }
            return Feriado(clave = clave, titulo = dto.title.trim(), detalle = detalle)
        }
    }
}
