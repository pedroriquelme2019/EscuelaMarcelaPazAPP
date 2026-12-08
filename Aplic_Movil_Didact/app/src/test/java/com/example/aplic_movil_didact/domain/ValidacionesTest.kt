package com.example.aplic_movil_didact.domain

import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.validacion.CodigoNumerico
import com.example.aplic_movil_didact.domain.validacion.ConLetraYNumero
import com.example.aplic_movil_didact.domain.validacion.EsDeRol
import com.example.aplic_movil_didact.domain.validacion.FormatoEmail
import com.example.aplic_movil_didact.domain.validacion.LongitudMaxima
import com.example.aplic_movil_didact.domain.validacion.ReglaValidacion
import com.example.aplic_movil_didact.domain.validacion.Requerido
import com.example.aplic_movil_didact.domain.validacion.TelefonoChileno
import com.example.aplic_movil_didact.domain.validacion.Validaciones
import com.example.aplic_movil_didact.domain.validacion.Validador
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import org.junit.Test

class ValidacionesTest {

    @Test
    fun `el validador devuelve el primer error de la lista de reglas`() {
        val validador = Validador(Requerido("vacío"), LongitudMaxima(3, "muy largo"))
        validador.validar("") shouldBe "vacío"
        validador.validar("abcd") shouldBe "muy largo"
        validador.validar("abc").shouldBeNull()
        validador.esValido("ab").shouldBeTrue()
    }

    @Test
    fun `se pueden agregar reglas nuevas heredando de ReglaValidacion`() {
        val soloPares = object : ReglaValidacion("debe ser par") {
            override fun cumple(valor: String) = (valor.toIntOrNull() ?: 1) % 2 == 0
        }
        Validador(listOf(soloPares)).validar("3") shouldBe "debe ser par"
        Validador(listOf(soloPares)).validar("4").shouldBeNull()
    }

    @Test
    fun `email del login exige formato y dominio del colegio`() {
        Validaciones.email.validar("") shouldBe "El correo es requerido"
        Validaciones.email.validar("ana@") shouldBe "Ingresa un correo válido"
        Validaciones.email.validar("ana@gmail.com")!! shouldContain "Usa tu correo del colegio"
        Validaciones.email.validar("ana.garcia@emp.cl").shouldBeNull()
        FormatoEmail("x").cumple(" ana@emp.cl ").shouldBeTrue()
    }

    @Test
    fun `en el registro solo pasan estudiantes y apoderados`() {
        Validaciones.emailRegistro.validar("nuevo@emp.cl").shouldBeNull()
        Validaciones.emailRegistro.validar("mama@apoderado.cl").shouldBeNull()
        Validaciones.emailRegistro.validar("profe@docente.cl")!! shouldContain "Solo se registran estudiantes y apoderados"
    }

    @Test
    fun `el pupilo debe ser un estudiante`() {
        Validaciones.emailPupilo.validar("ana@emp.cl").shouldBeNull()
        Validaciones.emailPupilo.validar("profe@docente.cl")!! shouldContain "correo de estudiante"
        EsDeRol(Rol.Docente, "x").cumple("profe@docente.cl").shouldBeTrue()
    }

    @Test
    fun `contrasena nueva pide largo y letra con numero`() {
        Validaciones.passwordNueva.validar("") shouldBe "La contraseña es requerida"
        Validaciones.passwordNueva.validar("abc1") shouldBe "Mínimo 6 caracteres"
        Validaciones.passwordNueva.validar("abcdefg") shouldBe "Debe tener al menos una letra y un número"
        Validaciones.passwordNueva.validar("a".repeat(31) + "1") shouldBe "Máximo 30 caracteres"
        Validaciones.passwordNueva.validar("clave123").shouldBeNull()
        ConLetraYNumero("x").cumple("123456").shouldBeFalse()
        Validaciones.passwordLogin.validar("12345") shouldBe "Mínimo 6 caracteres"
    }

    @Test
    fun `la confirmacion compara con la contrasena escrita`() {
        Validaciones.confirmacion("clave123").validar("") shouldBe "Repite la contraseña"
        Validaciones.confirmacion("clave123").validar("clave124") shouldBe "Las contraseñas no coinciden"
        Validaciones.confirmacion("clave123").validar("clave123").shouldBeNull()
    }

    @Test
    fun `nombre solo letras y con largo razonable`() {
        Validaciones.nombre.validar("") shouldBe "El nombre es requerido"
        Validaciones.nombre.validar("Al") shouldBe "Mínimo 3 caracteres"
        Validaciones.nombre.validar("Ana123") shouldBe "Solo letras y espacios"
        Validaciones.nombre.validar("x".repeat(61)) shouldBe "Máximo 60 caracteres"
        Validaciones.nombre.validar("María José Muñoz").shouldBeNull()
    }

    @Test
    fun `telefono chileno es opcional pero si viene debe ser valido`() {
        Validaciones.telefono.validar("").shouldBeNull()
        Validaciones.telefono.validar("9 1234 5678").shouldBeNull()
        Validaciones.telefono.validar("+56912345678").shouldBeNull()
        Validaciones.telefono.validar("56-9-1234-5678").shouldBeNull()
        Validaciones.telefono.validar("812345678") shouldBe "Formato válido: 9 1234 5678"
        TelefonoChileno("x").cumple("12345").shouldBeFalse()
    }

    @Test
    fun `codigo, nota, curso y textos largos`() {
        Validaciones.codigo.validar("") shouldBe "Ingresa el código que te llegó"
        Validaciones.codigo.validar("12a456") shouldBe "El código tiene 6 números"
        Validaciones.codigo.validar("123456").shouldBeNull()
        CodigoNumerico(4, "x").cumple(" 1234 ").shouldBeTrue()

        Validaciones.nota.validar("") shouldBe "Ingresa la nota"
        Validaciones.nota.validar("7.5")!! shouldContain "entre 1.0 y 7.0"
        Validaciones.nota.validar("6.5").shouldBeNull()

        Validaciones.curso.validar("") shouldBe "El curso es requerido"
        Validaciones.observacion.validar("x".repeat(301)) shouldBe "Máximo 300 caracteres"
        Validaciones.respuestaTarea.validar("x".repeat(2001)) shouldBe "Máximo 2000 caracteres"
        Validaciones.indicacionesInforme.validar("ok").shouldBeNull()
        Validaciones.contenidoInforme.validar("corto") shouldBe "Escribe al menos 20 caracteres"
        Validaciones.contenidoInforme.validar("") shouldBe "El informe no puede ir vacío"
    }
}
