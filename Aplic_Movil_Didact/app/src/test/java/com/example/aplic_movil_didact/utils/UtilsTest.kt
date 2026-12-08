package com.example.aplic_movil_didact.utils

import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class UtilsTest {

    @Test
    fun `las notas siempre se muestran con punto`() {
        Notas.formato(6.5f) shouldBe "6.5"
        Notas.formato(4f) shouldBe "4.0"
    }

    @Test
    fun `promedio y aprobacion`() {
        Notas.promedio(emptyList()).shouldBeNull()
        Notas.promedio(listOf(4f, 6f)) shouldBe 5f
        Notas.estaAprobada(4.0f).shouldBeTrue()
        Notas.estaAprobada(3.9f).shouldBeFalse()
    }

    @Test
    fun `la nota viaja al servidor sin decimales basura`() {
        (6.8f.toDouble() == 6.8).shouldBeFalse() // el problema que tenía Float -> Double
        Notas.aDouble(6.8f) shouldBe 6.8
        Notas.aDouble(4f) shouldBe 4.0
    }

    @Test
    fun `limpiar entrada cambia coma por punto y deja maximo 3 caracteres`() {
        Notas.limpiarEntrada("6,5") shouldBe "6.5"
        Notas.limpiarEntrada("6.5.4") shouldBe "6.5"
        Notas.limpiarEntrada("a7b") shouldBe "7"
        Notas.limpiarEntrada("5.55") shouldBe "5.5"
    }

    @Test
    fun `parsear solo acepta notas chilenas validas`() {
        Notas.parsear("6.5") shouldBe 6.5f
        Notas.parsear("7") shouldBe 7f
        Notas.parsear(" 1.0 ") shouldBe 1f
        Notas.parsear("7.5").shouldBeNull()
        Notas.parsear("0.9").shouldBeNull()
        Notas.parsear("6,5").shouldBeNull()
        Notas.parsear("").shouldBeNull()
    }

    @Test
    fun `contar palabras y correos`() {
        Texto.contarPalabras("") shouldBe 0
        Texto.contarPalabras("  hola   mundo \n chao ") shouldBe 3
        Texto.usuarioDeCorreo("ana.garcia@emp.cl") shouldBe "ana.garcia"
        Texto.normalizarCorreo("  Ana@EMP.cl ") shouldBe "ana@emp.cl"
    }

    @Test
    fun `el hash de la contrasena no es la contrasena y depende del correo`() {
        val hash = Seguridad.hashPassword("123456", "ana@emp.cl")
        hash shouldHaveLength 64
        hash shouldNotBe "123456"
        Seguridad.hashPassword("123456", " ANA@emp.cl") shouldBe hash
        Seguridad.hashPassword("123456", "otro@emp.cl") shouldNotBe hash
        Seguridad.coincide("123456", "ana@emp.cl", hash).shouldBeTrue()
        Seguridad.coincide("1234567", "ana@emp.cl", hash).shouldBeFalse()
        Seguridad.coincide("123456", "ana@emp.cl", "").shouldBeFalse()
    }

    private infix fun String.shouldHaveLength(n: Int) = this.length shouldBe n

    @Test
    fun `formato de fecha chileno`() {
        val utc = TimeZone.getTimeZone("UTC")
        formatoFecha(0L, utc) shouldBe "01/01/1970 00:00"
        formatoFechaCorta(86_400_000L, utc) shouldBe "02/01/1970"
    }

    @Test
    fun `parsear fechas en distintos formatos`() {
        CalendarioUtils.claveDeTexto("2026-09-18") shouldBe "2026-09-18"
        CalendarioUtils.claveDeTexto("18-09-2026") shouldBe "2026-09-18"
        CalendarioUtils.claveDeTexto("18/09/2026") shouldBe "2026-09-18"
        CalendarioUtils.claveDeTexto("mañana").shouldBeNull()
        CalendarioUtils.parsearFecha("2026-12-25").shouldNotBeNull().get(Calendar.MONTH) shouldBe Calendar.DECEMBER
    }

    @Test
    fun `el mes de septiembre 2026 parte martes y tiene 30 dias`() {
        val sept = Calendar.getInstance().apply { set(2026, Calendar.SEPTEMBER, 18, 10, 0) }.timeInMillis
        val celdas = CalendarioUtils.construirMes(sept, claveHoy = "2026-09-07", clavesFeriados = setOf("2026-09-18", "2026-09-19"))
        celdas shouldHaveSize 42
        celdas[0].shouldBeNull() // lunes 31 de agosto no se muestra
        val primero = celdas[1].shouldNotBeNull()
        primero.dia shouldBe 1
        primero.clave shouldBe "2026-09-01"
        celdas.filterNotNull() shouldHaveSize 30
        celdas.filterNotNull().first { it.dia == 18 }.esFeriado.shouldBeTrue()
        celdas.filterNotNull().first { it.dia == 7 }.esHoy.shouldBeTrue()
        celdas.filterNotNull().first { it.dia == 8 }.esHoy.shouldBeFalse()
    }

    @Test
    fun `navegar entre meses y nombres en espanol`() {
        val enero = Calendar.getInstance().apply { set(2027, Calendar.JANUARY, 15, 10, 0) }.timeInMillis
        val diciembre = CalendarioUtils.sumarMeses(enero, -1)
        CalendarioUtils.nombreMes(diciembre) shouldBe "Diciembre 2026"
        CalendarioUtils.claveDeMillis(CalendarioUtils.inicioDeMes(enero)) shouldBe "2027-01-01"
        val navidad = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 25, 10, 0) }.timeInMillis
        CalendarioUtils.nombreDia(navidad) shouldBe "Viernes 25 de diciembre"
    }
}
