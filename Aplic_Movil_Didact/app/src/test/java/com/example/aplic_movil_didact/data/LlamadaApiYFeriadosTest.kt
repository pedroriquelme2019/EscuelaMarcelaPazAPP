package com.example.aplic_movil_didact.data

import com.example.aplic_movil_didact.data.remote.LlamadaApi
import com.example.aplic_movil_didact.data.remote.dto.FeriadoDto
import com.example.aplic_movil_didact.data.repository.FeriadosRepository
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.testutil.FakeFeriadosApi
import com.example.aplic_movil_didact.testutil.respuestaError
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Test
import retrofit2.Response
import java.io.IOException

class LlamadaApiYFeriadosTest {

    @Test
    fun `respuesta exitosa devuelve el cuerpo`() = runTest {
        LlamadaApi.ejecutar { Response.success("hola") } shouldBe "hola"
        LlamadaApi.ejecutarSinCuerpo { Response.success(Unit) }
    }

    @Test
    fun `sin red se transforma en SinConexion`() = runTest {
        shouldThrow<AppException.SinConexion> { LlamadaApi.ejecutar<String> { throw IOException("x") } }
    }

    @Test
    fun `errores inesperados se transforman en Desconocido y AppException pasa tal cual`() = runTest {
        shouldThrow<AppException.Desconocido> { LlamadaApi.ejecutar<String> { throw IllegalStateException("json malo") } }
        shouldThrow<AppException.Conflicto> { LlamadaApi.ejecutar<String> { throw AppException.Conflicto("x") } }
    }

    @Test
    fun `cuerpo vacio en una respuesta exitosa es un error`() = runTest {
        shouldThrow<AppException.Desconocido> { LlamadaApi.ejecutar { Response.success<String>(null) } }
    }

    @Test
    fun `los codigos HTTP se transforman en la excepcion correcta con el mensaje del servidor`() = runTest {
        val e409 = shouldThrow<AppException.Conflicto> { LlamadaApi.ejecutar { respuestaError<String>(409, "El correo ya está registrado") } }
        e409.message shouldBe "El correo ya está registrado"
        shouldThrow<AppException.CredencialesInvalidas> { LlamadaApi.ejecutar { respuestaError<String>(401, "x") } }
        shouldThrow<AppException.NoEncontrado> { LlamadaApi.ejecutarSinCuerpo { respuestaError(404, "x") } }
        shouldThrow<AppException.DatosInvalidos> { LlamadaApi.ejecutar { respuestaError<String>(400, "x") } }
        shouldThrow<AppException.SinPermiso> { LlamadaApi.ejecutar { respuestaError<String>(403, "x") } }
        shouldThrow<AppException.Servidor> { LlamadaApi.ejecutar { respuestaError<String>(500, "x") } }.codigo shouldBe 500
    }

    @Test
    fun `si el error no trae JSON se usa un mensaje por defecto`() = runTest {
        val e = shouldThrow<AppException.DatosInvalidos> {
            LlamadaApi.ejecutar { Response.error<String>(422, "no es json".toResponseBody(null)) }
        }
        e.message shouldBe "Datos inválidos"
        LlamadaApi.leerMensaje("""{"mensaje":""}""").shouldBeNull()
        LlamadaApi.leerMensaje("""{"mensaje":"hola"}""") shouldBe "hola"
        LlamadaApi.errorPorCodigo(418, null).message shouldBe "Error del servidor (418)"
        LlamadaApi.errorPorCodigo(404, null).message shouldBe "No se encontró lo que buscabas"
        LlamadaApi.errorPorCodigo(401, null).message shouldBe "Correo o contraseña incorrectos"
        LlamadaApi.errorPorCodigo(403, null).message shouldBe "No tienes permiso para hacer esto"
        LlamadaApi.errorPorCodigo(409, null).message shouldBe "El registro ya existe"
    }

    @Test
    fun `feriados de dos anios, ordenados, sin repetidos y en cache`() = runTest {
        val api = FakeFeriadosApi()
        api.porAnio[2026] = listOf(
            FeriadoDto("2026-12-25", "Navidad", "Religioso", inalienable = true),
            FeriadoDto("2026-09-18", "Independencia Nacional", "Civil", extra = "Civil e Irrenunciable"),
            FeriadoDto("2026-09-18", "Independencia Nacional", "Civil"),
            FeriadoDto("fecha-mala", "Raro"),
            FeriadoDto("2026-10-12", "")
        )
        api.porAnio[2027] = listOf(FeriadoDto("2027-01-01", "Año Nuevo", type = "Civil"))
        val repo = FeriadosRepository(api) { 2026 }

        val lista = repo.obtenerFeriados().datosOrNull().shouldNotBeNull()
        lista.map { it.clave } shouldBe listOf("2026-09-18", "2026-12-25", "2027-01-01")
        lista[0].detalle shouldBe "Civil e Irrenunciable"
        lista[1].detalle shouldBe "Feriado irrenunciable"
        lista[2].detalle shouldBe "Feriado civil"
        api.llamadas shouldBe 2

        repo.obtenerFeriados() // sale de la caché
        api.llamadas shouldBe 2
        repo.obtenerFeriados(forzar = true)
        api.llamadas shouldBe 4
    }

    @Test
    fun `feriados sin internet o con respuesta rara devuelven error`() = runTest {
        val api = FakeFeriadosApi().apply { caido = true }
        val repo = FeriadosRepository(api) { 2026 }
        repo.obtenerFeriados().shouldBeInstanceOf<Resultado.Error>().excepcion.shouldBeInstanceOf<AppException.SinConexion>()
        api.caido = false
        api.respuestaRara = true
        repo.obtenerFeriados().shouldBeInstanceOf<Resultado.Error>().excepcion.shouldBeInstanceOf<AppException.Desconocido>()
        api.respuestaRara = false
        repo.obtenerFeriados().datosOrNull().shouldNotBeNull() shouldHaveSize 0
        FeriadosRepository.aFeriado(FeriadoDto("2026-01-01", "Año Nuevo")).shouldNotBeNull().detalle shouldBe ""
    }
}
