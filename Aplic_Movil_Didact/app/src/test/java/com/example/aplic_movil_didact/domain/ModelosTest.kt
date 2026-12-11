package com.example.aplic_movil_didact.domain

import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.CURSO_COMPLETO
import com.example.aplic_movil_didact.domain.model.CatalogoTareas
import com.example.aplic_movil_didact.domain.model.GeneradorInforme
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.recursos.NotificadorVacio
import com.example.aplic_movil_didact.domain.recursos.VibradorVacio
import com.example.aplic_movil_didact.testutil.entrega
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.Test

class ModelosTest {

    @Test
    fun `Resultado exito y error`() {
        val ok: Resultado<Int> = Resultado.Exito(5, "listo")
        ok.esExito.shouldBeTrue()
        ok.datosOrNull() shouldBe 5
        ok.mensajeError().shouldBeNull()

        val error: Resultado<Int> = Resultado.Error(AppException.Conflicto("repetido"))
        error.esExito.shouldBeFalse()
        error.datosOrNull().shouldBeNull()
        error.mensajeError() shouldBe "repetido"
    }

    @Test
    fun `las excepciones traen un mensaje por defecto`() {
        AppException.SinConexion().message!! shouldContain "Sin conexión"
        AppException.CredencialesInvalidas().message shouldBe "Correo o contraseña incorrectos"
        AppException.NoEncontrado().message shouldBe "No se encontró lo que buscabas"
        AppException.SinPermiso().message!! shouldContain "permiso"
        AppException.Servidor(500).message shouldBe "Error del servidor (500)"
        AppException.Servidor(503).codigo shouldBe 503
        AppException.Desconocido().message!! shouldContain "inesperado"
        AppException.DatosInvalidos("x").message shouldBe "x"
    }

    @Test
    fun `catalogo de tareas por unidad`() {
        CatalogoTareas.tareasDe("Unidad 2 · Geometría") shouldHaveSize 2
        CatalogoTareas.tareasDe("Unidad que no existe").shouldBeEmpty()
        CatalogoTareas.totalTareas() shouldBe 16
    }

    @Test
    fun `recursos vacios no hacen nada`() {
        NotificadorVacio.puedeNotificar().shouldBeFalse()
        NotificadorVacio.notificar("t", "m")
        VibradorVacio.vibrarError()
        VibradorVacio.vibrarExito()
    }

    @Test
    fun `el informe de una asignatura resume entregas, promedio y quienes necesitan apoyo`() {
        val entregas = listOf(
            entrega(1, nota = 6.0f),
            entrega(2, email = "carlos@emp.cl", nombre = "Carlos", nota = 3.5f),
            entrega(3, email = "maria@emp.cl", nombre = "María"),
            entrega(4, asignatura = "Lenguaje y Comunicación", unidad = "Unidad 1 · Comprensión Lectora", nota = 7.0f)
        )
        val texto = GeneradorInforme.generar("Matemática", entregas, 5, "Profe Marta", 0L)

        texto shouldContain "INFORME PEDAGÓGICO - Matemática"
        texto shouldContain "Docente: Profe Marta"
        texto shouldContain "Entregas recibidas: 3"
        texto shouldContain "Calificadas: 2 (por revisar: 1)"
        texto shouldContain "Promedio: 4.8"
        texto shouldContain "Notas bajo 4.0: 1"
        texto shouldContain "- Unidad 1 · Números y Operaciones / Tarea 1: 3 de 5 entregaron, promedio 4.8"
        texto shouldContain "- Carlos"
    }

    @Test
    fun `el informe del curso completo junta todas las asignaturas`() {
        val texto = GeneradorInforme.generar(
            CURSO_COMPLETO,
            listOf(entrega(1), entrega(2, asignatura = "Lenguaje y Comunicación", unidad = "Unidad 1 · Comprensión Lectora")),
            5, "Profe", 0L
        )
        texto shouldContain "Entregas recibidas: 2"
        texto shouldContain "Lenguaje y Comunicación / Unidad 1 · Comprensión Lectora / Tarea 1: 1 de 5 entregaron, sin notas todavía"
        texto shouldContain "Promedio: sin notas todavía"
        texto shouldContain "- Ninguno por ahora"
    }

    @Test
    fun `informe sin entregas`() {
        GeneradorInforme.generar("Historia y Geografía", emptyList(), 5, "Profe", 0L) shouldContain "- Sin entregas registradas"
    }
}
