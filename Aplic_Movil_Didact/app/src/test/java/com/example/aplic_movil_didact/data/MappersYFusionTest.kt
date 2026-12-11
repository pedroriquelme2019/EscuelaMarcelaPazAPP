package com.example.aplic_movil_didact.data

import com.example.aplic_movil_didact.data.local.DatosIniciales
import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.mapper.aDominio
import com.example.aplic_movil_didact.data.mapper.aDto
import com.example.aplic_movil_didact.data.mapper.aEntity
import com.example.aplic_movil_didact.data.mapper.aRequest
import com.example.aplic_movil_didact.data.mapper.estaSincronizada
import com.example.aplic_movil_didact.data.remote.dto.AsignaturaDto
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.InformeDto
import com.example.aplic_movil_didact.data.remote.dto.UnidadDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioDto
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.data.sync.FusionDatos
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.Docente
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Utp
import com.example.aplic_movil_didact.testutil.entrega
import com.example.aplic_movil_didact.utils.Seguridad
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import org.junit.Test

class MappersYFusionTest {

    @Test
    fun `usuario de Room pasa al dominio segun su rol`() {
        val entity = UsuarioEntity(email = "p@apoderado.cl", nombre = "Pati", rol = "Apoderado", emailPupilo = "ana@emp.cl")
        entity.aDominio().shouldBeInstanceOf<Apoderado>().emailPupilo shouldBe "ana@emp.cl"
        entity.copy(rol = "Rector").aDominio().shouldBeNull()
    }

    @Test
    fun `dto de usuario se normaliza al guardarlo en Room`() {
        val dto = UsuarioDto(id = 7, nombre = "Ana", email = " ANA@emp.cl ", rol = "estudiante", telefono = null, curso = "2° Básico A")
        val entity = dto.aEntity(passwordHash = "hash", fotoPath = "/foto.jpg")
        entity.email shouldBe "ana@emp.cl"
        entity.rol shouldBe "Estudiante"
        entity.remoteId shouldBe 7L
        entity.telefono shouldBe ""
        entity.passwordHash shouldBe "hash"
        entity.fotoPath shouldBe "/foto.jpg"
        dto.copy(rol = "Rector").aEntity().rol shouldBe "Rector"
    }

    @Test
    fun `usuario a request no manda contrasena vacia ni campos en blanco`() {
        val entity = UsuarioEntity(email = "a@emp.cl", nombre = "Ana", rol = "Estudiante", telefono = "", curso = "2° Básico A")
        val req = entity.aRequest(password = "  ")
        req.password.shouldBeNull()
        req.telefono.shouldBeNull()
        req.curso shouldBe "2° Básico A"
        entity.aRequest("clave123").password shouldBe "clave123"
    }

    @Test
    fun `usuario del dominio vuelve a entity con sus campos propios`() {
        Estudiante("a@emp.cl", "Ana", curso = "3° A").aEntity("h", pendiente = true).curso shouldBe "3° A"
        Docente("d@docente.cl", "Profe", curso = "2° B").aEntity("h", false).curso shouldBe "2° B"
        Apoderado("p@apoderado.cl", "Pati", emailPupilo = "a@emp.cl").aEntity("h", false).emailPupilo shouldBe "a@emp.cl"
        val utp = Utp("u@utp.cl", "Jefa").aEntity("h", true)
        utp.curso shouldBe ""
        utp.pendiente.shouldBeTrue()
    }

    @Test
    fun `asignaturas y unidades del servidor`() {
        AsignaturaDto(1, "Mate", "desc", false).aEntity() shouldBe AsignaturaEntity(1, "Mate", "desc", habilitada = false)
        UnidadDto(3, 2, "Unidad 1", true).aEntity() shouldBe UnidadEntity(3, 2, "Unidad 1")
    }

    @Test
    fun `entrega del servidor a Room y de vuelta`() {
        val dto = EntregaDto(id = 10, estudianteEmail = "Ana@emp.cl", estudianteNombre = "", asignatura = "Matemática",
            unidadTitulo = "U1", tareaTitulo = "Tarea 1", respuestaTexto = null, fechaEntrega = null, calificacion = 6.5)
        val e = dto.aEntity(fotoPath = "/f.jpg", ahora = 99L)
        e.estudianteEmail shouldBe "ana@emp.cl"
        e.estudianteNombre shouldBe "Ana"
        e.respuestaTexto shouldBe ""
        e.fechaEntrega shouldBe 99L
        e.calificacion shouldBe 6.5f
        e.calificada.shouldBeTrue()
        e.estaSincronizada().shouldBeTrue()
        EntregaDto(estado = EntregaDto.ESTADO_CALIFICADA).aEntity().calificada.shouldBeTrue()
        EntregaDto().aEntity().id shouldBe 0L

        val temporal = entrega(id = -5, nota = 5.0f, pendiente = true)
        temporal.estaSincronizada().shouldBeFalse()
        val enviado = temporal.aDto()
        enviado.id.shouldBeNull()
        enviado.estado shouldBe EntregaDto.ESTADO_CALIFICADA
        entrega(id = 8).aDto().estado shouldBe EntregaDto.ESTADO_ENTREGADA
        entrega(id = 8).aDto().id shouldBe 8L
    }

    @Test
    fun `informes del servidor a Room y de vuelta`() {
        val dto = InformeDto(id = 4, asignatura = "Mate", indicaciones = null, solicitadoPor = "UTP", fechaSolicitud = null)
        val i = dto.aEntity(ahora = 50L)
        i.indicaciones shouldBe ""
        i.fechaSolicitud shouldBe 50L
        InformeDto().aEntity(1L).id shouldBe 0L
        InformeEntity(id = -1, asignatura = "Mate", solicitadoPor = "UTP").aDto().id.shouldBeNull()
        InformeEntity(id = 3, asignatura = "Mate", solicitadoPor = "UTP").aDto().id shouldBe 3L
    }

    @Test
    fun `fusion de usuarios respeta lo local y borra lo que ya no existe`() {
        val locales = listOf(
            UsuarioEntity(email = "a@emp.cl", nombre = "Ana", rol = "Estudiante", passwordHash = "h1", fotoPath = "/a.jpg"),
            UsuarioEntity(email = "b@emp.cl", nombre = "Beto editado", rol = "Estudiante", pendiente = true),
            UsuarioEntity(email = "c@emp.cl", nombre = "Borrado", rol = "Estudiante")
        )
        val remotos = listOf(
            UsuarioEntity(email = "a@emp.cl", nombre = "Ana García", rol = "Estudiante", remoteId = 1),
            UsuarioEntity(email = "b@emp.cl", nombre = "Beto", rol = "Estudiante", remoteId = 2),
            UsuarioEntity(email = "d@emp.cl", nombre = "Nuevo", rol = "Estudiante", remoteId = 4)
        )
        val fusion = FusionDatos.fusionarUsuarios(locales, remotos)
        fusion.aEliminar shouldBe listOf("c@emp.cl")
        fusion.aGuardar shouldHaveSize 2
        val ana = fusion.aGuardar.first { it.email == "a@emp.cl" }
        ana.nombre shouldBe "Ana García"
        ana.passwordHash shouldBe "h1"
        ana.fotoPath shouldBe "/a.jpg"
    }

    @Test
    fun `fusion de entregas no pisa lo pendiente y conserva la foto local`() {
        val locales = listOf(
            entrega(id = 1).copy(fotoPath = "/foto1.jpg"),
            entrega(id = 2, tarea = "Tarea 2", nota = 6f, pendiente = true),
            entrega(id = -3, tarea = "Tarea 3", pendiente = true).copy(fotoPath = "/foto3.jpg")
        )
        val remotas = listOf(
            entrega(id = 1),
            entrega(id = 2, tarea = "Tarea 2"),
            entrega(id = 9, tarea = "Tarea 3")
        )
        val resultado = FusionDatos.fusionarEntregas(locales, remotas)
        resultado.map { it.id } shouldBe listOf(1L, 9L)
        resultado.first { it.id == 1L }.fotoPath shouldBe "/foto1.jpg"
        resultado.first { it.id == 9L }.fotoPath shouldBe "/foto3.jpg"
        FusionDatos.fusionarEntregas(emptyList(), listOf(entrega(id = 5).copy(fotoPath = "/x.jpg"))).first().fotoPath shouldBe "/x.jpg"
    }

    @Test
    fun `fusion de asignaturas, unidades e informes ignora lo pendiente`() {
        FusionDatos.fusionarAsignaturas(
            listOf(AsignaturaEntity(1, "A", "", pendiente = true)),
            listOf(AsignaturaEntity(1, "A", ""), AsignaturaEntity(2, "B", ""))
        ).map { it.id } shouldBe listOf(2)
        FusionDatos.fusionarUnidades(
            listOf(UnidadEntity(1, 1, "U", pendiente = true)),
            listOf(UnidadEntity(1, 1, "U"), UnidadEntity(2, 1, "U2"))
        ).map { it.id } shouldBe listOf(2)
        FusionDatos.fusionarInformes(
            listOf(InformeEntity(5, "A", solicitadoPor = "x", pendiente = true)),
            listOf(InformeEntity(5, "A", solicitadoPor = "x"), InformeEntity(6, "B", solicitadoPor = "x"))
        ).map { it.id } shouldBe listOf(6L)
    }

    @Test
    fun `datos iniciales tienen los 5 roles y contrasenas en hash`() {
        val usuarios = DatosIniciales.usuarios()
        usuarios.map { it.rol }.toSet() shouldBe Rol.todos().map { it.nombre }.toSet()
        usuarios.all { Seguridad.coincide(DatosIniciales.PASSWORD_DEMO, it.email, it.passwordHash) }.shouldBeTrue()
        DatosIniciales.asignaturas() shouldHaveSize 4
        DatosIniciales.unidades() shouldHaveSize 8
        DatosIniciales.unidades().map { it.asignaturaId }.toSet() shouldBe setOf(1, 2, 3, 4)
    }

    @Test
    fun `la sesion guarda al usuario y solo se actualiza si es el mismo`() {
        val sesion = SesionManager()
        sesion.haySesion().shouldBeFalse()
        sesion.iniciar(Estudiante("a@emp.cl", "Ana"))
        sesion.haySesion().shouldBeTrue()
        sesion.actualizar(Estudiante("otro@emp.cl", "Otro"))
        sesion.actual?.email shouldBe "a@emp.cl"
        sesion.actualizar(Estudiante("a@emp.cl", "Ana María"))
        sesion.usuario.value?.nombre shouldBe "Ana María"
        sesion.cerrar()
        sesion.actual.shouldBeNull()
    }
}
