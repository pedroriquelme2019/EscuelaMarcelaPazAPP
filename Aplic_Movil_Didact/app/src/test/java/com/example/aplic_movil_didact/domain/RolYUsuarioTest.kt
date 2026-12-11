package com.example.aplic_movil_didact.domain

import com.example.aplic_movil_didact.domain.model.Administrador
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.Docente
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Permiso
import com.example.aplic_movil_didact.domain.model.Pestana
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.domain.model.UsuarioFactory
import com.example.aplic_movil_didact.domain.model.Utp
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test

class RolYUsuarioTest {

    @Test
    fun `hay 5 roles y cada uno tiene un dominio distinto`() {
        Rol.todos() shouldHaveSize 5
        Rol.todos().map { it.dominio }.toSet() shouldHaveSize 5
    }

    @Test
    fun `el rol se detecta por el dominio del correo sin importar mayusculas ni espacios`() {
        Rol.desdeCorreo("ana.garcia@emp.cl") shouldBe Rol.Estudiante
        Rol.desdeCorreo("  PATRICIA@APODERADO.CL ") shouldBe Rol.Apoderado
        Rol.desdeCorreo("profe@docente.cl") shouldBe Rol.Docente
        Rol.desdeCorreo("jefa@utp.cl") shouldBe Rol.Utp
        Rol.desdeCorreo("admin@admin.cl") shouldBe Rol.Administrador
        Rol.desdeCorreo("alguien@gmail.com").shouldBeNull()
    }

    @Test
    fun `desdeNombre encuentra el rol y devuelve null si no existe`() {
        Rol.desdeNombre("utp") shouldBe Rol.Utp
        Rol.desdeNombre(" Docente ") shouldBe Rol.Docente
        Rol.desdeNombre("Director").shouldBeNull()
        Rol.desdeNombre(null).shouldBeNull()
    }

    @Test
    fun `cada rol tiene permisos diferenciados`() {
        Rol.Estudiante.tiene(Permiso.ENTREGAR_TAREAS).shouldBeTrue()
        Rol.Estudiante.tiene(Permiso.CALIFICAR).shouldBeFalse()
        Rol.Docente.tiene(Permiso.CALIFICAR).shouldBeTrue()
        Rol.Docente.tiene(Permiso.HABILITAR_CONTENIDO).shouldBeFalse()
        Rol.Utp.tiene(Permiso.HABILITAR_CONTENIDO).shouldBeTrue()
        Rol.Utp.tiene(Permiso.CALIFICAR).shouldBeFalse()
        Rol.Apoderado.tiene(Permiso.VER_NOTAS_PUPILO).shouldBeTrue()
        Rol.Administrador.tiene(Permiso.GESTIONAR_USUARIOS).shouldBeTrue()
        Rol.Administrador.tiene(Permiso.VER_ASIGNATURAS).shouldBeFalse()
    }

    @Test
    fun `solo estudiantes y apoderados se pueden registrar solos`() {
        Rol.todos().filter { it.puedeAutoRegistrarse } shouldBe listOf(Rol.Estudiante, Rol.Apoderado)
        Rol.dominiosAutoRegistro() shouldBe "@emp.cl o @apoderado.cl"
        Rol.dominiosValidos() shouldBe "@emp.cl, @apoderado.cl, @docente.cl, @utp.cl, @admin.cl"
    }

    @Test
    fun `las pestanas dependen del rol`() {
        Rol.Estudiante.pestanas shouldBe listOf(Pestana.INICIO, Pestana.MIS_NOTAS, Pestana.AJUSTES)
        Rol.Apoderado.pestanas shouldBe listOf(Pestana.PUPILO, Pestana.AJUSTES)
        Rol.Administrador.pestanas shouldBe listOf(Pestana.USUARIOS, Pestana.AJUSTES)
        Pestana.INFORMES.titulo shouldBe "Informes"
    }

    @Test
    fun `la fabrica crea la subclase correcta segun el rol (polimorfismo)`() {
        val usuarios: List<Usuario> = Rol.todos().map {
            UsuarioFactory.crear(it, "x${it.dominio}", "Nombre Apellido", curso = "3° Básico", emailPupilo = "hijo@emp.cl")
        }
        usuarios[0].shouldBeInstanceOf<Estudiante>().curso shouldBe "3° Básico"
        usuarios[1].shouldBeInstanceOf<Apoderado>().emailPupilo shouldBe "hijo@emp.cl"
        usuarios[2].shouldBeInstanceOf<Docente>()
        usuarios[3].shouldBeInstanceOf<Utp>()
        usuarios[4].shouldBeInstanceOf<Administrador>()
        // cada uno responde distinto al mismo mensaje
        usuarios.map { it.descripcionCorta() }.toSet() shouldHaveSize 5
    }

    @Test
    fun `descripcion y saludo cambian segun el tipo de usuario`() {
        Estudiante("a@emp.cl", "Ana García").descripcionCorta() shouldBe "Estudiante · 2° Básico A"
        Estudiante("a@emp.cl", "Ana García").saludo() shouldBe "Hola, Ana"
        Docente("p@docente.cl", "Marta Rojas").saludo() shouldBe "Hola, profe Marta"
        Docente("p@docente.cl", "Marta Rojas").descripcionCorta() shouldBe "Docente · 2° Básico A"
        Apoderado("x@apoderado.cl", "Pati").descripcionCorta() shouldBe "Apoderado (sin pupilo asociado)"
        Apoderado("x@apoderado.cl", "Pati", emailPupilo = "ana@emp.cl").descripcionCorta() shouldBe "Apoderado de ana@emp.cl"
        Apoderado("x@apoderado.cl", "Pati", emailPupilo = "ana@emp.cl").tienePupilo().shouldBeTrue()
        Utp("u@utp.cl", "Jefa UTP").descripcionCorta() shouldBe "Unidad Técnico Pedagógica"
        Administrador("a@admin.cl", "Admin").saludo() shouldBe "Panel de administración"
        Administrador("a@admin.cl", "Admin").descripcionCorta() shouldBe "Administrador del sistema"
    }

    @Test
    fun `iniciales, permisos y pestanas del usuario`() {
        val ana = Estudiante("ana@emp.cl", "  ana  maría garcía ")
        ana.iniciales() shouldBe "AM"
        ana.primerNombre() shouldBe "ana"
        Estudiante("x@emp.cl", "   ").iniciales() shouldBe "?"
        ana.puede(Permiso.ENTREGAR_TAREAS).shouldBeTrue()
        ana.pestanas() shouldBe Rol.Estudiante.pestanas
        ana.toString() shouldBe "Estudiante(ana@emp.cl)"
    }

    @Test
    fun `dos usuarios con los mismos datos son iguales`() {
        Estudiante("a@emp.cl", "Ana") shouldBe Estudiante("a@emp.cl", "Ana")
        Estudiante("a@emp.cl", "Ana").hashCode() shouldBe Estudiante("a@emp.cl", "Otro").hashCode()
        Estudiante("a@emp.cl", "Ana") shouldNotBe Estudiante("a@emp.cl", "Ana", telefono = "912345678")
        (Estudiante("a@emp.cl", "Ana") as Any) shouldNotBe "a@emp.cl"
    }
}
