package com.example.aplic_movil_didact.data

import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.InformeDto
import com.example.aplic_movil_didact.data.repository.AcademicoRepository
import com.example.aplic_movil_didact.data.repository.MENSAJE_PENDIENTE
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.testutil.Entorno
import com.example.aplic_movil_didact.testutil.entrega
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test

class AcademicoRepositoryTest {

    private fun <T> Resultado<T>.error(): AppException = shouldBeInstanceOf<Resultado.Error>().excepcion

    private suspend fun Entorno.entregarAna(tarea: String = "Tarea 1") = academicoRepo.entregarTarea(
        "ana.garcia@emp.cl", "Ana García", "Matemática", "Unidad 1 · Números y Operaciones", tarea,
        "  Mi respuesta  ", null, "/fotos/cuaderno.jpg"
    )

    // ---------- Asignaturas y unidades ----------

    @Test
    fun `observar asignaturas habilitadas o todas`() = runTest {
        val e = Entorno().sembrar()
        e.asignaturaDao.guardar(e.asignaturaDao.obtenerTodas().first().copy(habilitada = false))
        e.academicoRepo.observarAsignaturas(soloHabilitadas = true).first() shouldHaveSize 3
        e.academicoRepo.observarAsignaturas(soloHabilitadas = false).first() shouldHaveSize 4
        e.academicoRepo.observarUnidades(2, soloHabilitadas = false).first() shouldHaveSize 2
    }

    @Test
    fun `refrescar contenido trae los cambios del servidor pero respeta lo pendiente`() = runTest {
        val e = Entorno().sembrar()
        e.academicoApi.asignaturas[1] = e.academicoApi.asignaturas[1].copy(habilitada = false)
        e.academicoApi.unidades[0] = e.academicoApi.unidades[0].copy(habilitada = false)
        e.unidadDao.guardar(e.unidadDao.obtenerTodas().first { it.id == 2 }.copy(titulo = "Cambio local", pendiente = true))

        e.academicoRepo.refrescarContenido().esExito.shouldBeTrue()

        e.asignaturaDao.obtenerTodas().first { it.id == 2 }.habilitada.shouldBeFalse()
        e.unidadDao.obtenerTodas().first { it.id == 1 }.habilitada.shouldBeFalse()
        e.unidadDao.obtenerTodas().first { it.id == 2 }.titulo shouldBe "Cambio local"
        e.academicoRepo.observarUnidades(1, soloHabilitadas = true).first() shouldHaveSize 1
    }

    @Test
    fun `UTP deshabilita una asignatura con y sin conexion`() = runTest {
        val e = Entorno().sembrar()
        val mate = e.asignaturaDao.obtenerTodas().first { it.id == 2 }
        val r = e.academicoRepo.cambiarEstadoAsignatura(mate)
        r.datosOrNull().shouldNotBeNull().habilitada.shouldBeFalse()
        e.academicoApi.asignaturas.first { it.id == 2 }.habilitada.shouldBeFalse()

        e.apagarServidores()
        val offline = e.academicoRepo.cambiarEstadoAsignatura(e.asignaturaDao.obtenerTodas().first { it.id == 2 })
        offline.shouldBeInstanceOf<Resultado.Exito<*>>().mensaje shouldBe MENSAJE_PENDIENTE
        e.asignaturaDao.obtenerPendientes() shouldHaveSize 1

        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.academicoApi.asignaturas.first { it.id == 2 }.habilitada.shouldBeTrue()
        e.asignaturaDao.obtenerPendientes().shouldBeEmpty()
    }

    @Test
    fun `si el servidor rechaza el cambio de estado se deshace`() = runTest {
        val e = Entorno().sembrar()
        e.academicoApi.errorForzado = 500
        val mate = e.asignaturaDao.obtenerTodas().first { it.id == 2 }
        e.academicoRepo.cambiarEstadoAsignatura(mate).error().shouldBeInstanceOf<AppException.Servidor>()
        e.asignaturaDao.obtenerTodas().first { it.id == 2 }.habilitada.shouldBeTrue()
        val unidad = e.unidadDao.obtenerTodas().first()
        e.academicoRepo.cambiarEstadoUnidad(unidad).error().shouldBeInstanceOf<AppException.Servidor>()
        e.unidadDao.obtenerTodas().first().habilitada.shouldBeTrue()
    }

    @Test
    fun `UTP deshabilita una unidad con y sin conexion`() = runTest {
        val e = Entorno().sembrar()
        val unidad = e.unidadDao.obtenerTodas().first { it.id == 3 }
        e.academicoRepo.cambiarEstadoUnidad(unidad).datosOrNull().shouldNotBeNull().habilitada.shouldBeFalse()
        e.apagarServidores()
        e.academicoRepo.cambiarEstadoUnidad(e.unidadDao.obtenerTodas().first { it.id == 3 }).esExito.shouldBeTrue()
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.academicoApi.unidades.first { it.id == 3 }.habilitada.shouldBeTrue()
    }

    // ---------- Entregas ----------

    @Test
    fun `entregar con conexion guarda con el id del servidor y conserva la foto local`() = runTest {
        val e = Entorno().sembrar()
        val r = e.entregarAna()
        val guardada = r.datosOrNull().shouldNotBeNull()
        (guardada.id > 0).shouldBeTrue()
        guardada.respuestaTexto shouldBe "Mi respuesta"
        guardada.fotoPath shouldBe "/fotos/cuaderno.jpg"
        guardada.pendiente.shouldBeFalse()
        e.academicoApi.entregas shouldHaveSize 1
        e.academicoRepo.observarEntregasDe("ANA.GARCIA@emp.cl").first() shouldHaveSize 1
    }

    @Test
    fun `no se puede entregar dos veces la misma tarea`() = runTest {
        val e = Entorno().sembrar()
        e.entregarAna()
        e.entregarAna().error().shouldBeInstanceOf<AppException.Conflicto>().message shouldBe AcademicoRepository.MENSAJE_YA_ENTREGADA
    }

    @Test
    fun `si el servidor ya la tenia (otro telefono) tambien se rechaza`() = runTest {
        val e = Entorno().sembrar()
        e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", asignatura = "Matemática",
            unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1"))
        e.entregarAna().error().shouldBeInstanceOf<AppException.Conflicto>()
        e.academicoApi.errorForzado = 500
        e.entregarAna("Tarea 2").error().shouldBeInstanceOf<AppException.Servidor>()
    }

    @Test
    fun `entregar sin conexion queda pendiente con id negativo y se sube al volver la conexion`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        val r = e.entregarAna()
        r.shouldBeInstanceOf<Resultado.Exito<*>>().mensaje shouldBe MENSAJE_PENDIENTE
        val temporal = r.datosOrNull().shouldNotBeNull()
        (temporal.id < 0).shouldBeTrue()
        temporal.pendiente.shouldBeTrue()
        val otra = e.entregarAna("Tarea 2").datosOrNull().shouldNotBeNull()
        (otra.id != temporal.id).shouldBeTrue()

        e.academicoRepo.sincronizarPendientes().error().shouldBeInstanceOf<AppException.SinConexion>()
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 2
        e.academicoApi.entregas shouldHaveSize 2
        val locales = e.entregaDao.obtenerTodas()
        locales shouldHaveSize 2
        locales.all { it.id > 0 && !it.pendiente }.shouldBeTrue()
        locales.first { it.tareaTitle == "Tarea 1" }.fotoPath shouldBe "/fotos/cuaderno.jpg"
    }

    @Test
    fun `al sincronizar, si el servidor ya tenia la entrega pendiente se descarta la local`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        e.entregarAna()
        e.prenderServidores()
        e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", asignatura = "Matemática",
            unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1"))
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 0
        e.entregaDao.obtenerTodas().shouldBeEmpty()
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl").esExito.shouldBeTrue()
        e.entregaDao.obtenerTodas() shouldHaveSize 1
    }

    @Test
    fun `refrescar entregas reemplaza la cache pero mantiene lo pendiente`() = runTest {
        val e = Entorno().sembrar()
        e.entregaDao.guardar(entrega(id = 900, tarea = "Tarea 2")) // ya no existe en el servidor
        e.entregaDao.guardar(entrega(id = -1, tarea = "Tarea 1", pendiente = true))
        e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "carlos.lopez@emp.cl", estudianteNombre = "Carlos López",
            asignatura = "Matemática", unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1", calificacion = 5.5))
        e.academicoRepo.refrescarEntregas().esExito.shouldBeTrue()
        val todas = e.academicoRepo.observarEntregas().first()
        todas.map { it.id }.toSet() shouldBe setOf(-1L, 500L)
        todas.first { it.id == 500L }.calificada.shouldBeTrue()
        e.apagarServidores()
        e.academicoRepo.refrescarEntregas().error().shouldBeInstanceOf<AppException.SinConexion>()
    }

    @Test
    fun `observar una entrega puntual`() = runTest {
        val e = Entorno().sembrar()
        e.entregarAna()
        e.academicoRepo.observarEntrega("ana.garcia@emp.cl", "Matemática", "Unidad 1 · Números y Operaciones", "Tarea 1").first().shouldNotBeNull()
        e.academicoRepo.observarEntrega("ana.garcia@emp.cl", "Matemática", "Unidad 1 · Números y Operaciones", "Tarea 2").first().shouldBeNull()
    }

    @Test
    fun `calificar con conexion, sin conexion y con error del servidor`() = runTest {
        val e = Entorno().sembrar()
        val entregada = e.entregarAna().datosOrNull()!!
        e.academicoRepo.calificar(entregada, 6.5f, "  Muy bien  ").datosOrNull().shouldNotBeNull().observacion shouldBe "Muy bien"
        e.academicoApi.entregas.first().calificacion shouldBe 6.5

        e.apagarServidores()
        val offline = e.academicoRepo.calificar(e.entregaDao.obtenerTodas().first(), 7.0f, "")
        offline.shouldBeInstanceOf<Resultado.Exito<*>>().mensaje shouldBe MENSAJE_PENDIENTE
        e.entregaDao.obtenerTodas().first().observacion.shouldBeNull()
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.academicoApi.entregas.first().calificacion shouldBe 7.0

        e.academicoApi.errorForzado = 500
        e.academicoRepo.calificar(e.entregaDao.obtenerTodas().first(), 3.0f, "").error().shouldBeInstanceOf<AppException.Servidor>()
        e.entregaDao.obtenerTodas().first().calificacion shouldBe 7.0f
    }

    @Test
    fun `calificar una entrega que aun no llega al servidor la sube completa con nota`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        val temporal = e.entregarAna().datosOrNull()!!
        e.academicoRepo.calificar(temporal, 5.0f, "ok").datosOrNull().shouldNotBeNull().pendiente.shouldBeTrue()
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.academicoApi.entregas.first().calificacion shouldBe 5.0
    }

    @Test
    fun `una nota pendiente de una entrega borrada en el servidor se descarta`() = runTest {
        val e = Entorno().sembrar()
        val entregada = e.entregarAna().datosOrNull()!!
        e.academicoApi.entregas.clear()
        e.entregaDao.guardar(entregada.copy(calificacion = 4f, calificada = true, pendiente = true))
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 0
        e.entregaDao.obtenerTodas().shouldBeEmpty()
        // pendiente sin nota (caso raro): solo se marca como sincronizada
        e.entregaDao.guardar(entrega(id = 77, pendiente = true))
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 0
        e.entregaDao.obtenerTodas().first().pendiente.shouldBeFalse()
    }

    @Test
    fun `devolver entrega la elimina del servidor y de Room`() = runTest {
        val e = Entorno().sembrar()
        val entregada = e.entregarAna().datosOrNull()!!
        e.academicoRepo.devolverEntrega(entregada).esExito.shouldBeTrue()
        e.academicoApi.entregas.shouldBeEmpty()
        e.entregaDao.obtenerTodas().shouldBeEmpty()
        // una que ya no estaba en el servidor igual se borra
        e.entregaDao.guardar(entrega(id = 321))
        e.academicoRepo.devolverEntrega(entrega(id = 321)).esExito.shouldBeTrue()
        // una temporal se borra solo local
        e.entregaDao.guardar(entrega(id = -9, pendiente = true))
        e.academicoRepo.devolverEntrega(entrega(id = -9)).esExito.shouldBeTrue()
        e.entregaDao.obtenerTodas().shouldBeEmpty()
        // sin conexión no se puede
        e.entregaDao.guardar(entrega(id = 55))
        e.apagarServidores()
        e.academicoRepo.devolverEntrega(entrega(id = 55)).error().shouldBeInstanceOf<AppException.SinConexion>()
    }

    // ---------- Informes ----------

    @Test
    fun `solicitar, responder y refrescar informes con conexion`() = runTest {
        val e = Entorno().sembrar()
        val solicitado = e.academicoRepo.solicitarInforme("Matemática", "  Revisar avance  ", "Jefa UTP").datosOrNull().shouldNotBeNull()
        solicitado.indicaciones shouldBe "Revisar avance"
        e.academicoApi.informes shouldHaveSize 1
        val respondido = e.academicoRepo.responderInforme(solicitado, "Contenido del informe pedagógico", "Profe").datosOrNull().shouldNotBeNull()
        respondido.enviado.shouldBeTrue()
        e.academicoApi.informes.first().enviado.shouldBeTrue()
        e.academicoApi.informes.add(InformeDto(id = 999, asignatura = "Ciencias Naturales", solicitadoPor = "Jefa UTP", fechaSolicitud = 5L))
        e.academicoRepo.refrescarInformes().esExito.shouldBeTrue()
        e.academicoRepo.observarInformes().first() shouldHaveSize 2
    }

    @Test
    fun `informes sin conexion quedan pendientes y se suben despues`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        val temporal = e.academicoRepo.solicitarInforme("Curso completo", "", "Jefa UTP").datosOrNull().shouldNotBeNull()
        (temporal.id < 0).shouldBeTrue()
        e.academicoRepo.responderInforme(temporal, "Informe hecho sin conexión", "Profe").esExito.shouldBeTrue()
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        val enServidor = e.academicoApi.informes.single()
        enServidor.enviado.shouldBeTrue()
        enServidor.contenido shouldBe "Informe hecho sin conexión"
        e.informeDao.obtenerTodos().single().pendiente.shouldBeFalse()
    }

    @Test
    fun `respuesta pendiente de un informe ya sincronizado`() = runTest {
        val e = Entorno().sembrar()
        val solicitado = e.academicoRepo.solicitarInforme("Matemática", "", "Jefa UTP").datosOrNull()!!
        e.apagarServidores()
        e.academicoRepo.responderInforme(solicitado, "Respuesta offline del docente", "Profe")
            .shouldBeInstanceOf<Resultado.Exito<*>>().mensaje shouldBe MENSAJE_PENDIENTE
        e.prenderServidores()
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.academicoApi.informes.single().contenido shouldBe "Respuesta offline del docente"
        // si el informe ya no existe en el servidor, la respuesta pendiente se descarta
        e.informeDao.guardar(InformeEntity(id = 4444, asignatura = "X", solicitadoPor = "UTP", contenido = "x", enviado = true, pendiente = true))
        e.academicoRepo.sincronizarPendientes().datosOrNull() shouldBe 0
        e.informeDao.obtenerTodos().none { it.id == 4444L }.shouldBeTrue()
    }

    @Test
    fun `errores del servidor en informes`() = runTest {
        val e = Entorno().sembrar()
        val solicitado = e.academicoRepo.solicitarInforme("Matemática", "", "Jefa UTP").datosOrNull()!!
        e.academicoApi.errorForzado = 500
        e.academicoRepo.solicitarInforme("Matemática", "", "Jefa UTP").error().shouldBeInstanceOf<AppException.Servidor>()
        e.academicoRepo.responderInforme(solicitado, "contenido", "Profe").error().shouldBeInstanceOf<AppException.Servidor>()
        e.informeDao.obtenerTodos().single().enviado.shouldBeFalse()
        e.academicoRepo.eliminarInforme(solicitado).error().shouldBeInstanceOf<AppException.Servidor>()
    }

    @Test
    fun `eliminar solicitudes de informe`() = runTest {
        val e = Entorno().sembrar()
        val solicitado = e.academicoRepo.solicitarInforme("Matemática", "", "Jefa UTP").datosOrNull()!!
        e.academicoRepo.eliminarInforme(solicitado).esExito.shouldBeTrue()
        e.academicoApi.informes.shouldBeEmpty()
        e.academicoRepo.eliminarInforme(solicitado.copy(enviado = true)).error().shouldBeInstanceOf<AppException.Conflicto>()
        val temporal = InformeEntity(id = -3, asignatura = "X", solicitadoPor = "UTP", pendiente = true)
        e.informeDao.guardar(temporal)
        e.academicoRepo.eliminarInforme(temporal).esExito.shouldBeTrue()
        val fantasma = InformeEntity(id = 3333, asignatura = "X", solicitadoPor = "UTP")
        e.informeDao.guardar(fantasma)
        e.academicoRepo.eliminarInforme(fantasma).esExito.shouldBeTrue()
        e.informeDao.obtenerTodos().shouldBeEmpty()
    }

    // ---------- Sincronización completa ----------

    @Test
    fun `sincronizar todo sube pendientes y baja todo`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        e.entregarAna()
        e.prenderServidores()
        e.academicoApi.informes.add(InformeDto(id = 1, asignatura = "Matemática", solicitadoPor = "UTP", fechaSolicitud = 1L))
        e.academicoRepo.sincronizarTodo("ana.garcia@emp.cl").datosOrNull() shouldBe 1
        e.informeDao.obtenerTodos() shouldHaveSize 1
        e.apagarServidores()
        e.academicoRepo.sincronizarTodo(null).error().shouldBeInstanceOf<AppException.SinConexion>()
    }

    @Test
    fun `si falla un paso del refresco se informa el error`() = runTest {
        val e = Entorno().sembrar()
        val api = object : com.example.aplic_movil_didact.data.remote.api.AcademicoApi by e.academicoApi {
            override suspend fun informes() = com.example.aplic_movil_didact.testutil.respuestaError<List<InformeDto>>(500, "caído")
        }
        val repo = AcademicoRepository(e.asignaturaDao, e.unidadDao, e.entregaDao, e.informeDao, api) { e.ahora }
        repo.sincronizarTodo(null).error().shouldBeInstanceOf<AppException.Servidor>()
    }

    @Test
    fun `servidor disponible`() = runTest {
        val e = Entorno().sembrar()
        e.academicoRepo.servidorDisponible().shouldBeTrue()
        e.apagarServidores()
        e.academicoRepo.servidorDisponible().shouldBeFalse()
    }
}
