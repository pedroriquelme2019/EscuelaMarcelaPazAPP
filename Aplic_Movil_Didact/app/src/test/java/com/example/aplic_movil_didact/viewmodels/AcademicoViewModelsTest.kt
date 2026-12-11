package com.example.aplic_movil_didact.viewmodels

import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.FeriadoDto
import com.example.aplic_movil_didact.testutil.Entorno
import com.example.aplic_movil_didact.testutil.MainDispatcherRule
import com.example.aplic_movil_didact.testutil.entrega
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

/** Inicio, asignatura (unidades/tareas) y entrega de tareas. */
class AcademicoViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // ---------- Inicio ----------

    @Test
    fun `el estudiante ve solo asignaturas habilitadas y el calendario con feriados`() = runTest {
        val e = Entorno().sembrar()
        e.feriadosApi.porAnio[2026] = listOf(FeriadoDto("2026-09-18", "Independencia Nacional", "Civil", inalienable = true))
        e.asignaturaDao.guardar(e.asignaturaDao.obtenerTodas().first { it.id == 4 }.copy(habilitada = false))
        e.entrarComo("ana.garcia@emp.cl")
        val vm = HomeViewModel(e.sesion, e.academicoRepo, e.feriadosRepo)
        val s = vm.uiState.value
        s.asignaturas shouldHaveSize 3
        s.cargandoAsignaturas.shouldBeFalse()
        s.puedeHabilitar.shouldBeFalse()
        s.feriados shouldHaveSize 1
        s.clavesFeriados shouldBe setOf("2026-09-18")
        s.feriadosDe("2026-09-18").first().titulo shouldBe "Independencia Nacional"
        s.feriadosDe("2026-09-19").shouldBeEmpty()
        // el estudiante no puede deshabilitar nada
        vm.toggleAsignatura(s.asignaturas.first())
        e.asignaturaDao.obtenerTodas().count { it.habilitada } shouldBe 3
    }

    @Test
    fun `UTP ve todas y puede habilitar o deshabilitar`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("utp@utp.cl")
        val vm = HomeViewModel(e.sesion, e.academicoRepo, e.feriadosRepo)
        vm.uiState.value.puedeHabilitar.shouldBeTrue()
        vm.toggleAsignatura(vm.uiState.value.asignaturas.first())
        vm.uiState.value.mensaje shouldBe "Asignatura deshabilitada"
        vm.uiState.value.asignaturas shouldHaveSize 4
        vm.mensajeMostrado()
        vm.uiState.value.mensaje.shouldBeNull()
        e.academicoApi.errorForzado = 500
        vm.toggleAsignatura(vm.uiState.value.asignaturas.first())
        vm.uiState.value.mensaje.shouldNotBeNull()
    }

    @Test
    fun `si la API de feriados falla se muestra el error y se puede reintentar`() = runTest {
        val e = Entorno().sembrar()
        e.feriadosApi.caido = true
        e.entrarComo("ana.garcia@emp.cl")
        val vm = HomeViewModel(e.sesion, e.academicoRepo, e.feriadosRepo)
        vm.uiState.value.errorFeriados.shouldNotBeNull()
        e.feriadosApi.caido = false
        vm.cargarFeriados(forzar = true)
        vm.uiState.value.errorFeriados.shouldBeNull()
        vm.uiState.value.cargandoFeriados.shouldBeFalse()
    }

    // ---------- Asignatura ----------

    @Test
    fun `el estudiante ve las unidades habilitadas con sus tareas y lo que ya entrego`() = runTest {
        val e = Entorno().sembrar()
        e.unidadDao.guardar(e.unidadDao.obtenerTodas().first { it.id == 4 }.copy(habilitada = false))
        e.entregaDao.guardar(entrega(id = 1, nota = 6.5f))
        e.entrarComo("ana.garcia@emp.cl")
        val vm = AsignaturaViewModel(e.sesion, e.academicoRepo, e.usuarioRepo)
        vm.cargar(2, "Matemática")
        val s = vm.uiState.value
        s.esEstudiante.shouldBeTrue()
        s.cargando.shouldBeFalse()
        s.unidades shouldHaveSize 1
        val tareas = s.unidades.first().tareas
        tareas shouldHaveSize 2
        tareas[0].entregaPropia.shouldNotBeNull().calificacion shouldBe 6.5f
        tareas[1].entregaPropia.shouldBeNull()
        vm.cargar(2, "Matemática") // no vuelve a cargar lo mismo
        vm.uiState.value.asignaturaNombre shouldBe "Matemática"
    }

    @Test
    fun `docente ve cuantos entregaron y el promedio de cada tarea`() = runTest {
        val e = Entorno().sembrar()
        e.entregaDao.guardar(entrega(id = 1, nota = 6.0f))
        e.entregaDao.guardar(entrega(id = 2, email = "carlos.lopez@emp.cl", nombre = "Carlos López", nota = 4.0f))
        e.entregaDao.guardar(entrega(id = 3, email = "maria.torres@emp.cl", nombre = "María Torres"))
        e.entrarComo("profesor@docente.cl")
        val vm = AsignaturaViewModel(e.sesion, e.academicoRepo, e.usuarioRepo)
        vm.cargar(2, "Matemática")
        val tarea1 = vm.uiState.value.unidades.first().tareas.first()
        vm.uiState.value.puedeCalificar.shouldBeTrue()
        tarea1.entregaron shouldBe 3
        tarea1.calificadas shouldBe 2
        tarea1.porRevisar shouldBe 1
        tarea1.promedio shouldBe 5.0f
        tarea1.totalEstudiantes shouldBe 5
        tarea1.progreso shouldBe 0.6f
        TareaConEstado(tarea1.tarea, null, emptyList(), 0).progreso shouldBe 0f
    }

    @Test
    fun `UTP habilita y deshabilita unidades`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("utp@utp.cl")
        val vm = AsignaturaViewModel(e.sesion, e.academicoRepo, e.usuarioRepo)
        vm.cargar(1, "Lenguaje y Comunicación")
        vm.uiState.value.puedeHabilitar.shouldBeTrue()
        val unidad = vm.uiState.value.unidades.first().unidad
        vm.toggleUnidad(unidad)
        vm.uiState.value.mensaje shouldBe "Unidad deshabilitada"
        vm.uiState.value.unidades shouldHaveSize 2 // UTP sigue viendo la deshabilitada
        vm.uiState.value.unidades.first().unidad.habilitada.shouldBeFalse()
        vm.mensajeMostrado()
        e.academicoApi.errorForzado = 500
        vm.toggleUnidad(vm.uiState.value.unidades.first().unidad)
        vm.uiState.value.mensaje.shouldNotBeNull()
    }

    @Test
    fun `un docente no puede cambiar unidades y se puede cambiar de asignatura`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("profesor@docente.cl")
        val vm = AsignaturaViewModel(e.sesion, e.academicoRepo, e.usuarioRepo)
        vm.cargar(3, "Ciencias Naturales")
        vm.toggleUnidad(vm.uiState.value.unidades.first().unidad)
        e.unidadDao.obtenerTodas().all { it.habilitada }.shouldBeTrue()
        vm.cargar(4, "Historia y Geografía")
        vm.uiState.value.asignaturaId shouldBe 4
        vm.uiState.value.unidades.first().unidad.titulo shouldBe "Unidad 1 · Chile en el Tiempo"
    }

    // ---------- Entregar tarea ----------

    private suspend fun tareaVm(e: Entorno): TareaViewModel {
        e.entrarComo("ana.garcia@emp.cl")
        return TareaViewModel(e.sesion, e.academicoRepo, e.notificador, e.vibrador).apply {
            cargar("Tarea 1", "Matemática", "Unidad 1 · Números y Operaciones")
        }
    }

    @Test
    fun `la tarea muestra su descripcion y cuenta palabras`() = runTest {
        val e = Entorno().sembrar()
        val vm = tareaVm(e)
        val s = vm.uiState.value
        s.descripcion shouldContain "suma y resta"
        s.estudianteNombre shouldBe "Ana García"
        s.cargando.shouldBeFalse()
        s.yaEntregada.shouldBeFalse()
        s.puedeEnviar.shouldBeFalse()
        vm.onRespuestaChange("dos más dos es cuatro")
        vm.uiState.value.palabras shouldBe 5
        vm.uiState.value.puedeEnviar.shouldBeTrue()
    }

    @Test
    fun `no se puede entregar vacio`() = runTest {
        val e = Entorno().sembrar()
        val vm = tareaVm(e)
        vm.entregar()
        vm.uiState.value.respuestaError shouldBe "Escribe tu respuesta, adjunta un archivo o saca una foto"
        e.vibrador.errores shouldBe 1
        vm.onRespuestaChange("x".repeat(2001))
        vm.entregar()
        vm.uiState.value.respuestaError shouldBe "Máximo 2000 caracteres"
    }

    @Test
    fun `entregar con foto del cuaderno manda notificacion de comprobante y bloquea la tarea`() = runTest {
        val e = Entorno().sembrar()
        val vm = tareaVm(e)
        vm.onPermisoCamara(false)
        vm.uiState.value.permisoCamaraDenegado.shouldBeTrue()
        vm.onFotoTomada("/data/fotos/tarea_123.jpg")
        vm.entregar()
        val s = vm.uiState.value
        s.mensaje shouldBe "¡Tarea entregada!"
        s.yaEntregada.shouldBeTrue()
        s.entregaExistente.shouldNotBeNull().nombreArchivo shouldBe "tarea_123.jpg"
        e.notificador.enviadas.first().first shouldBe "Comprobante de entrega"
        e.vibrador.exitos shouldBe 1
        vm.entregar() // ya entregada: no hace nada
        e.academicoApi.entregas shouldHaveSize 1
        vm.mensajeMostrado()
        vm.uiState.value.mensaje.shouldBeNull()
    }

    @Test
    fun `entregar con archivo adjunto sin permiso de notificaciones`() = runTest {
        val e = Entorno().sembrar()
        e.notificador.permitido = false
        val vm = tareaVm(e)
        vm.onArchivoSeleccionado("guia.pdf")
        vm.onFotoTomada("/x/foto.jpg")
        vm.quitarFoto()
        vm.uiState.value.fotoPath.shouldBeNull()
        vm.entregar()
        vm.uiState.value.entregaExistente.shouldNotBeNull().nombreArchivo shouldBe "guia.pdf"
        e.notificador.enviadas.shouldBeEmpty()
    }

    @Test
    fun `si el servidor ya tenia la entrega se muestra el error`() = runTest {
        val e = Entorno().sembrar()
        e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", asignatura = "Matemática",
            unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1"))
        val vm = tareaVm(e)
        vm.onArchivoSeleccionado("guia.pdf")
        vm.quitarArchivo()
        vm.uiState.value.nombreArchivo.shouldBeNull()
        vm.onRespuestaChange("respuesta")
        vm.entregar()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        e.vibrador.errores shouldBe 1
    }

    @Test
    fun `sin sesion no carga y recargar la misma tarea no hace nada`() = runTest {
        val e = Entorno().sembrar()
        val vm = TareaViewModel(e.sesion, e.academicoRepo, e.notificador, e.vibrador)
        vm.cargar("Tarea 1", "Matemática", "Unidad 1 · Números y Operaciones")
        vm.uiState.value.cargando.shouldBeTrue()
        vm.entregar()
        e.entrarComo("ana.garcia@emp.cl")
        vm.cargar("Tarea 1", "Matemática", "Unidad 1 · Números y Operaciones")
        vm.cargar("Tarea 1", "Matemática", "Unidad 1 · Números y Operaciones")
        vm.uiState.value.cargando.shouldBeFalse()
        vm.cargar("Tarea 9", "Matemática", "Unidad 1 · Números y Operaciones")
        vm.uiState.value.descripcion shouldBe ""
    }
}
