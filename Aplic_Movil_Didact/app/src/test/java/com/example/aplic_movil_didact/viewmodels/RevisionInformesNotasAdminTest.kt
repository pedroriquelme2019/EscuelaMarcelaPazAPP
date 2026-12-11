package com.example.aplic_movil_didact.viewmodels

import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.CURSO_COMPLETO
import com.example.aplic_movil_didact.domain.model.Rol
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

class RevisionInformesNotasAdminTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // ---------- Revisión de avances ----------

    private suspend fun Entorno.conEntregasEnServidor(): Entorno {
        listOf(
            EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García", asignatura = "Matemática",
                unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1", fechaEntrega = 10),
            EntregaDto(estudianteEmail = "carlos.lopez@emp.cl", estudianteNombre = "Carlos López", asignatura = "Matemática",
                unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1", calificacion = 3.0, fechaEntrega = 20),
            EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García", asignatura = "Lenguaje y Comunicación",
                unidadTitulo = "Unidad 1 · Comprensión Lectora", tareaTitulo = "Tarea 1", calificacion = 7.0, fechaEntrega = 30)
        ).forEach { academicoApi.agregarEntrega(it) }
        academicoRepo.refrescarEntregas()
        return this
    }

    @Test
    fun `resumen de avances por asignatura y filtros`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("profesor@docente.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(null)
        val r = vm.uiState.value.resumen
        vm.uiState.value.puedeCalificar.shouldBeTrue()
        vm.uiState.value.puedeDevolver.shouldBeTrue()
        r.total shouldBe 3
        r.pendientes shouldBe 1
        r.calificadas shouldBe 2
        r.promedio shouldBe 5.0f
        r.grupos.map { it.asignatura }.toSet() shouldBe setOf("Matemática", "Lenguaje y Comunicación")
        r.grupos.first { it.asignatura == "Matemática" }.entregas.first().calificada.shouldBeFalse() // las pendientes primero

        vm.cambiarFiltro(FiltroEstado.PENDIENTES)
        vm.uiState.value.resumen.grupos.flatMap { it.entregas } shouldHaveSize 1
        vm.cambiarFiltro(FiltroEstado.CALIFICADAS)
        vm.uiState.value.resumen.grupos.flatMap { it.entregas } shouldHaveSize 2
        FiltroEstado.TODAS.etiqueta shouldBe "Todas"
        vm.cargar(null) // mismo filtro: no recarga
    }

    @Test
    fun `revisar una tarea muestra quienes faltan`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("profesor@docente.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(FiltroTarea("Tarea 1", "Matemática", "Unidad 1 · Números y Operaciones"))
        val r = vm.uiState.value.resumen
        r.total shouldBe 2
        r.entregaron shouldBe 2
        r.totalEstudiantes shouldBe 5
        r.faltan.toSet() shouldBe setOf("María Torres", "Juan Pérez", "Sofía Muñoz")
    }

    @Test
    fun `calificar con la nota escrita con coma y validacion`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("profesor@docente.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(null)
        val pendiente = vm.uiState.value.resumen.grupos.flatMap { it.entregas }.first { !it.calificada }
        vm.seleccionar(pendiente)
        vm.uiState.value.notaTexto shouldBe ""
        vm.guardarCalificacion()
        vm.uiState.value.notaError shouldBe "Ingresa la nota"
        vm.onNotaChange("8")
        vm.guardarCalificacion()
        vm.uiState.value.notaError.shouldNotBeNull()
        vm.onNotaChange("6,8")
        vm.uiState.value.notaTexto shouldBe "6.8"
        vm.onObservacionChange("x".repeat(301))
        vm.guardarCalificacion()
        vm.uiState.value.observacionError shouldBe "Máximo 300 caracteres"
        vm.onObservacionChange("Muy bien")
        vm.guardarCalificacion()
        vm.uiState.value.entregaSeleccionada.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "Nota guardada"
        e.academicoApi.entregas.first { it.id == pendiente.id }.calificacion shouldBe 6.8
        vm.uiState.value.resumen.pendientes shouldBe 0
        e.vibrador.exitos shouldBe 1
        vm.mensajeMostrado()
    }

    @Test
    fun `si falla la nota el detalle queda abierto y UTP no puede calificar ni devolver`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("profesor@docente.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(null)
        val calificada = vm.uiState.value.resumen.grupos.flatMap { it.entregas }.first { it.calificada }
        vm.seleccionar(calificada)
        vm.uiState.value.notaTexto shouldNotBeBlankAnd "."
        e.academicoApi.errorForzado = 500
        vm.onNotaChange("5.0")
        vm.guardarCalificacion()
        vm.uiState.value.entregaSeleccionada.shouldNotBeNull()
        vm.cerrarDetalle()
        vm.uiState.value.entregaSeleccionada.shouldBeNull()

        e.entrarComo("utp@utp.cl")
        val utp = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        utp.cargar(null)
        utp.uiState.value.puedeCalificar.shouldBeFalse()
        utp.seleccionar(calificada)
        utp.guardarCalificacion()
        utp.pedirDevolucion()
        utp.uiState.value.confirmarDevolucion.shouldBeFalse()
        utp.confirmarDevolucion()
        e.academicoApi.entregas shouldHaveSize 3
    }

    private infix fun String.shouldNotBeBlankAnd(contiene: String) {
        isNotBlank().shouldBeTrue()
        this shouldContain contiene
    }

    @Test
    fun `devolver una entrega la borra para que el estudiante la haga de nuevo`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("profesor@docente.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(null)
        val una = vm.uiState.value.resumen.grupos.flatMap { it.entregas }.first()
        vm.confirmarDevolucion() // sin selección no hace nada
        vm.seleccionar(una)
        vm.pedirDevolucion()
        vm.uiState.value.confirmarDevolucion.shouldBeTrue()
        vm.cancelarDevolucion()
        vm.uiState.value.confirmarDevolucion.shouldBeFalse()
        vm.pedirDevolucion()
        vm.confirmarDevolucion()
        vm.uiState.value.entregaSeleccionada.shouldBeNull()
        vm.uiState.value.resumen.total shouldBe 2
        e.academicoApi.entregas shouldHaveSize 2

        e.apagarServidores()
        val otra = vm.uiState.value.resumen.grupos.flatMap { it.entregas }.first()
        vm.seleccionar(otra)
        vm.pedirDevolucion()
        vm.confirmarDevolucion()
        vm.uiState.value.entregaSeleccionada.shouldNotBeNull()
        vm.uiState.value.mensaje.shouldNotBeNull()
    }

    @Test
    fun `la entrega abierta se actualiza si llega la nota desde el servidor`() = runTest {
        val e = Entorno().sembrar().conEntregasEnServidor()
        e.entrarComo("utp@utp.cl")
        val vm = RevisionViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.cargar(null)
        val pendiente = vm.uiState.value.resumen.grupos.flatMap { it.entregas }.first { !it.calificada }
        vm.seleccionar(pendiente)
        e.academicoApi.calificar(pendiente.id, com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest(5.5, "ok"))
        e.academicoRepo.refrescarEntregas()
        vm.uiState.value.entregaSeleccionada.shouldNotBeNull().calificacion shouldBe 5.5f
        // si la borran, queda la copia que estaba abierta
        e.academicoApi.entregas.clear()
        e.academicoRepo.refrescarEntregas()
        vm.uiState.value.entregaSeleccionada.shouldNotBeNull()
    }

    // ---------- Informes ----------

    @Test
    fun `UTP solicita un informe, valida y puede eliminarlo mientras este pendiente`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("utp@utp.cl")
        val vm = InformesViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador) { 0L }
        vm.uiState.value.puedeSolicitar.shouldBeTrue()
        vm.uiState.value.opcionesAsignatura shouldHaveSize 5
        vm.abrirSolicitud()
        vm.uiState.value.mostrarSolicitud.shouldBeTrue()
        vm.onAsignaturaSeleccionada("Matemática")
        vm.onIndicacionesChange("x".repeat(301))
        vm.solicitar()
        vm.uiState.value.indicacionesError shouldBe "Máximo 300 caracteres"
        vm.onIndicacionesChange("Revisar el avance de geometría")
        vm.solicitar()
        vm.uiState.value.mostrarSolicitud.shouldBeFalse()
        vm.uiState.value.informes shouldHaveSize 1
        vm.uiState.value.pendientes shouldBe 1
        e.academicoApi.informes.first().indicaciones shouldBe "Revisar el avance de geometría"

        val informe = vm.uiState.value.informes.first()
        vm.pedirEliminar(informe)
        vm.uiState.value.informeAEliminar.shouldNotBeNull()
        vm.cancelarEliminar()
        vm.uiState.value.informeAEliminar.shouldBeNull()
        vm.pedirEliminar(informe)
        vm.confirmarEliminar()
        vm.uiState.value.informes.shouldBeEmpty()
        vm.confirmarEliminar() // nada que eliminar
        vm.abrirSolicitud()
        vm.cerrarSolicitud()
        vm.uiState.value.mostrarSolicitud.shouldBeFalse()
        vm.mensajeMostrado()
        vm.uiState.value.mensaje.shouldBeNull()
    }

    @Test
    fun `si no se puede solicitar se muestra el error`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("utp@utp.cl")
        val vm = InformesViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        e.academicoApi.errorForzado = 500
        vm.abrirSolicitud()
        vm.solicitar()
        vm.uiState.value.mostrarSolicitud.shouldBeTrue()
        vm.uiState.value.mensaje.shouldNotBeNull()
    }

    @Test
    fun `el docente responde con el borrador generado y UTP lo lee`() = runTest {
        val e = Entorno().sembrar()
        e.entregaDao.guardar(entrega(id = 1, nota = 6.0f))
        e.entrarComo("utp@utp.cl")
        e.academicoRepo.solicitarInforme("Matemática", "", "Jefa UTP")
        e.entrarComo("profesor@docente.cl")
        val vm = InformesViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador) { 0L }
        vm.uiState.value.puedeResponder.shouldBeTrue()
        vm.uiState.value.puedeSolicitar.shouldBeFalse()
        vm.abrirSolicitud()
        vm.uiState.value.mostrarSolicitud.shouldBeFalse()
        val informe = vm.uiState.value.informes.first()
        vm.abrirRespuesta(informe)
        vm.uiState.value.borrador shouldContain "Entregas recibidas: 1"
        vm.uiState.value.borrador shouldContain "Promedio: 6.0"
        vm.onBorradorChange("corto")
        vm.enviarRespuesta()
        vm.uiState.value.borradorError shouldBe "Escribe al menos 20 caracteres"
        vm.onBorradorChange("El curso va bien, todos entregaron a tiempo.")
        vm.enviarRespuesta()
        vm.uiState.value.informeAResponder.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "Informe enviado a UTP"
        e.academicoApi.informes.first().enviado.shouldBeTrue()

        val respondido = vm.uiState.value.informes.first()
        vm.abrirRespuesta(respondido) // ya enviado: no se abre
        vm.uiState.value.informeAResponder.shouldBeNull()
        vm.ver(respondido)
        vm.uiState.value.informeAVer.shouldNotBeNull()
        vm.cerrarVer()
        vm.uiState.value.informeAVer.shouldBeNull()
        vm.pedirEliminar(respondido) // el docente no elimina
        vm.uiState.value.informeAEliminar.shouldBeNull()
    }

    @Test
    fun `responder con error del servidor deja el dialogo abierto`() = runTest {
        val e = Entorno().sembrar()
        e.informeDao.guardar(InformeEntity(id = 50, asignatura = CURSO_COMPLETO, solicitadoPor = "Jefa UTP"))
        e.academicoApi.informes.add(com.example.aplic_movil_didact.data.remote.dto.InformeDto(id = 50, asignatura = CURSO_COMPLETO, solicitadoPor = "Jefa UTP"))
        e.entrarComo("profesor@docente.cl")
        val vm = InformesViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.vibrador)
        vm.abrirRespuesta(vm.uiState.value.informes.first())
        vm.cerrarRespuesta()
        vm.uiState.value.informeAResponder.shouldBeNull()
        vm.abrirRespuesta(vm.uiState.value.informes.first())
        e.academicoApi.errorForzado = 500
        vm.enviarRespuesta()
        vm.uiState.value.informeAResponder.shouldNotBeNull()
        vm.uiState.value.mensaje.shouldNotBeNull()
    }

    // ---------- Notas (estudiante y apoderado) ----------

    @Test
    fun `mis notas agrupa por asignatura y calcula promedios`() = runTest {
        val e = Entorno().sembrar()
        e.entregaDao.guardar(entrega(id = 1, nota = 6.0f))
        e.entregaDao.guardar(entrega(id = 2, tarea = "Tarea 2", nota = 3.0f))
        e.entregaDao.guardar(entrega(id = 3, asignatura = "Ciencias Naturales", unidad = "Unidad 1 · El Cuerpo Humano"))
        e.entrarComo("ana.garcia@emp.cl")
        val vm = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)
        val s = vm.uiState.value
        s.esApoderado.shouldBeFalse()
        s.estudianteNombre shouldBe "Ana García"
        s.totalEntregas shouldBe 3
        s.calificadas shouldBe 2
        s.enRevision shouldBe 1
        s.bajoCuatro shouldBe 1
        s.promedioGeneral shouldBe 4.5f
        s.grupos shouldHaveSize 2
        e.notificador.enviadas.shouldBeEmpty() // la primera carga no avisa
    }

    @Test
    fun `cuando llega una nota nueva se avisa con una notificacion`() = runTest {
        val e = Entorno().sembrar()
        val creada = e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García",
            asignatura = "Matemática", unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1"))
        val creada2 = e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García",
            asignatura = "Matemática", unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 2"))
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl")
        e.entrarComo("ana.garcia@emp.cl")
        val vm = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)

        e.academicoApi.calificar(creada.id!!, com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest(6.5, "ok"))
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl")
        e.notificador.enviadas shouldHaveSize 1
        e.notificador.enviadas.first().first shouldBe "¡Tienes una nota nueva!"
        e.notificador.enviadas.first().second shouldContain "6.5"
        vm.uiState.value.calificadas shouldBe 1

        e.notificador.permitido = false
        e.academicoApi.calificar(creada2.id!!, com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest(5.0, null))
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl")
        e.notificador.enviadas shouldHaveSize 1
    }

    @Test
    fun `el apoderado ve las notas de su pupilo y recibe aviso de varias notas`() = runTest {
        val e = Entorno().sembrar()
        val a = e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García",
            asignatura = "Matemática", unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 1"))
        val b = e.academicoApi.agregarEntrega(EntregaDto(estudianteEmail = "ana.garcia@emp.cl", estudianteNombre = "Ana García",
            asignatura = "Matemática", unidadTitulo = "Unidad 1 · Números y Operaciones", tareaTitulo = "Tarea 2"))
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl")
        e.entrarComo("patricia.garcia@apoderado.cl")
        val vm = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)
        vm.uiState.value.esApoderado.shouldBeTrue()
        vm.uiState.value.estudianteEmail shouldBe "ana.garcia@emp.cl"
        vm.uiState.value.estudianteNombre shouldBe "Ana García"
        vm.uiState.value.totalEntregas shouldBe 2

        e.academicoApi.calificar(a.id!!, com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest(6.0, null))
        e.academicoApi.calificar(b.id!!, com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest(5.0, null))
        e.academicoRepo.refrescarEntregas("ana.garcia@emp.cl")
        e.notificador.enviadas.single().first shouldBe "Nueva nota de Ana García"
        e.notificador.enviadas.single().second shouldBe "Se publicaron 2 notas nuevas"
    }

    @Test
    fun `apoderado sin pupilo y vista sin sesion`() = runTest {
        val e = Entorno().sembrar()
        e.sesion.iniciar(Apoderado("nuevo@apoderado.cl", "Nuevo Apoderado"))
        val vm = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)
        vm.uiState.value.sinPupilo.shouldBeTrue()
        vm.uiState.value.cargando.shouldBeFalse()
        e.sesion.cerrar()
        val vacio = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)
        vacio.uiState.value.sinPupilo.shouldBeFalse()
        vacio.uiState.value.cargando.shouldBeFalse()
    }

    @Test
    fun `si el pupilo no esta en Room se usa el nombre de sus entregas o el correo`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioDao.eliminar("ana.garcia@emp.cl")
        e.entrarComo("patricia.garcia@apoderado.cl")
        val vm = NotasViewModel(e.sesion, e.academicoRepo, e.usuarioRepo, e.notificador)
        vm.uiState.value.estudianteNombre shouldBe "ana.garcia@emp.cl"
        e.entregaDao.guardar(entrega(id = 1))
        vm.uiState.value.estudianteNombre shouldBe "Ana García"
    }

    // ---------- Administración de usuarios ----------

    @Test
    fun `lista, filtro por rol y busqueda`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        val vm = AdminUsuariosViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.uiState.value.usuarios shouldHaveSize 9
        vm.uiState.value.cantidad(Rol.Estudiante) shouldBe 5
        vm.uiState.value.visibles.first().rol shouldBe "Estudiante" // ordenados por rol
        vm.cambiarFiltro(Rol.Docente)
        vm.uiState.value.visibles shouldHaveSize 1
        vm.cambiarFiltro(null)
        vm.onBusquedaChange("garcía")
        vm.uiState.value.visibles.map { it.email }.toSet() shouldBe setOf("ana.garcia@emp.cl", "patricia.garcia@apoderado.cl")
        vm.onBusquedaChange("@utp")
        vm.uiState.value.visibles shouldHaveSize 1
    }

    @Test
    fun `crear un docente con validacion de dominio segun el rol`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        val vm = AdminUsuariosViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.guardar() // sin formulario no hace nada
        vm.abrirNuevo()
        vm.uiState.value.form.shouldNotBeNull().esNuevo.shouldBeTrue()
        vm.guardar()
        vm.uiState.value.form!!.nombreError.shouldNotBeNull()
        vm.uiState.value.form!!.passwordError.shouldNotBeNull()
        vm.onRolChange(Rol.Docente)
        vm.uiState.value.form!!.necesitaCurso.shouldBeTrue()
        vm.onNombreChange("Marta Rojas")
        vm.onEmailChange("marta@emp.cl")
        vm.onTelefonoChange("912345678")
        vm.onCursoChange("3° Básico B")
        vm.onPasswordChange("clave123")
        vm.guardar()
        vm.uiState.value.form!!.emailError shouldBe "Para Docente el correo debe terminar en @docente.cl"
        vm.onEmailChange("marta@docente.cl")
        vm.guardar()
        vm.uiState.value.form.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "Usuario creado"
        e.usuariosApi.cuentas.any { it.dto.email == "marta@docente.cl" && it.dto.curso == "3° Básico B" }.shouldBeTrue()
        vm.mensajeMostrado()
    }

    @Test
    fun `crear un apoderado exige pupilo y un correo repetido marca el campo`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        val vm = AdminUsuariosViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.abrirNuevo()
        vm.onRolChange(Rol.Apoderado)
        vm.uiState.value.form!!.necesitaPupilo.shouldBeTrue()
        vm.onNombreChange("Luis Pérez")
        vm.onEmailChange("patricia.garcia@apoderado.cl")
        vm.onPasswordChange("clave123")
        vm.guardar()
        vm.uiState.value.form!!.emailPupiloError.shouldNotBeNull()
        vm.onEmailPupiloChange("juan.perez@emp.cl")
        vm.guardar()
        vm.uiState.value.form!!.emailError shouldBe "El correo ya está registrado"
        e.apagarServidores()
        vm.onEmailChange("luis@apoderado.cl")
        vm.guardar()
        vm.uiState.value.mensaje.shouldNotBeNull()
        vm.cerrarForm()
        vm.uiState.value.form.shouldBeNull()
    }

    @Test
    fun `editar un usuario sin cambiar la contrasena`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        e.usuarioRepo.refrescarUsuarios()
        val vm = AdminUsuariosViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        val juan = vm.uiState.value.usuarios.first { it.email == "juan.perez@emp.cl" }
        vm.abrirEdicion(juan)
        val form = vm.uiState.value.form.shouldNotBeNull()
        form.esNuevo.shouldBeFalse()
        form.rol shouldBe Rol.Estudiante
        vm.onNombreChange("Juan Pablo Pérez")
        vm.guardar()
        vm.uiState.value.mensaje shouldBe "Usuario actualizado"
        e.usuariosApi.cuentas.first { it.dto.email == "juan.perez@emp.cl" }.let {
            it.dto.nombre shouldBe "Juan Pablo Pérez"
            it.password shouldBe "123456"
        }
        vm.abrirEdicion(UsuarioEntity(email = "raro@emp.cl", nombre = "Raro", rol = "Rector"))
        vm.uiState.value.form!!.rol shouldBe Rol.Estudiante
    }

    @Test
    fun `eliminar usuarios con confirmacion y sin poder borrarse a si mismo`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        e.usuarioRepo.refrescarUsuarios()
        val vm = AdminUsuariosViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.pedirEliminar(vm.uiState.value.usuarios.first { it.email == "admin@admin.cl" })
        vm.uiState.value.usuarioAEliminar.shouldBeNull()
        vm.uiState.value.mensaje shouldBe "No puedes eliminar tu propia cuenta"
        val sofia = vm.uiState.value.usuarios.first { it.email == "sofia.munoz@emp.cl" }
        vm.pedirEliminar(sofia)
        vm.cancelarEliminar()
        vm.uiState.value.usuarioAEliminar.shouldBeNull()
        vm.confirmarEliminar() // nada seleccionado
        vm.pedirEliminar(sofia)
        vm.confirmarEliminar()
        vm.uiState.value.usuarios.none { it.email == "sofia.munoz@emp.cl" }.shouldBeTrue()
        vm.uiState.value.mensaje shouldBe "Usuario eliminado"
        e.apagarServidores()
        vm.pedirEliminar(vm.uiState.value.usuarios.first { it.email == "juan.perez@emp.cl" })
        vm.confirmarEliminar()
        vm.uiState.value.usuarios.any { it.email == "juan.perez@emp.cl" }.shouldBeTrue()
    }
}
