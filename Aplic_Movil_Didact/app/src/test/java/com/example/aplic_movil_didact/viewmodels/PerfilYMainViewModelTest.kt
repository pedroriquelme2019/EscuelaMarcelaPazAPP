package com.example.aplic_movil_didact.viewmodels

import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Pestana
import com.example.aplic_movil_didact.domain.model.Utp
import com.example.aplic_movil_didact.testutil.Entorno
import com.example.aplic_movil_didact.testutil.MainDispatcherRule
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PerfilYMainViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // ---------- Perfil ----------

    @Test
    fun `el perfil parte con los datos de la sesion`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.uiState.value.nombre shouldBe "Ana García"
        vm.uiState.value.hayCambios.shouldBeFalse()
        vm.onTelefonoChange("912345678")
        vm.uiState.value.hayCambios.shouldBeTrue()
    }

    @Test
    fun `guardar perfil con foto de la camara`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.login("ana.garcia@emp.cl", "123456")
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.onPermisoCamara(false)
        vm.uiState.value.permisoCamaraDenegado.shouldBeTrue()
        vm.onFotoTomada("/fotos/perfil.jpg")
        vm.uiState.value.permisoCamaraDenegado.shouldBeFalse()
        vm.onNombreChange("Ana María García")
        vm.guardar()
        vm.uiState.value.mensaje shouldBe "Perfil actualizado"
        e.sesion.actual?.fotoPath shouldBe "/fotos/perfil.jpg"
        e.vibrador.exitos shouldBe 1
        vm.quitarFoto()
        vm.uiState.value.fotoPath.shouldBeNull()
        vm.mensajeMostrado()
        vm.uiState.value.mensaje.shouldBeNull()
    }

    @Test
    fun `perfil con datos invalidos o rechazado por el servidor`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.onNombreChange("A1")
        vm.onTelefonoChange("123")
        vm.guardar()
        vm.uiState.value.nombreError.shouldNotBeNull()
        vm.uiState.value.telefonoError.shouldNotBeNull()
        vm.onNombreChange("Ana García")
        vm.onTelefonoChange("")
        e.usuariosApi.errorForzado = 400
        vm.guardar()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        e.vibrador.errores shouldBe 2
    }

    @Test
    fun `cambiar contrasena desde el perfil`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.toggleCambioPassword()
        vm.uiState.value.mostrarCambioPassword.shouldBeTrue()
        vm.cambiarPassword()
        vm.uiState.value.passwordActualError.shouldNotBeNull()
        vm.onPasswordActualChange("123456")
        vm.onPasswordNuevaChange("123456")
        vm.onConfirmacionChange("123456")
        vm.cambiarPassword()
        vm.uiState.value.passwordNuevaError!! shouldContain "letra y un número"
        vm.onPasswordNuevaChange("clave123")
        vm.onConfirmacionChange("clave124")
        vm.cambiarPassword()
        vm.uiState.value.confirmacionError shouldBe "Las contraseñas no coinciden"

        vm.onPasswordActualChange("malaclave")
        vm.onConfirmacionChange("clave123")
        vm.cambiarPassword()
        vm.uiState.value.passwordActualError shouldBe "La contraseña actual no es correcta"

        vm.onPasswordActualChange("123456")
        vm.cambiarPassword()
        vm.uiState.value.mostrarCambioPassword.shouldBeFalse()
        vm.uiState.value.mensaje shouldBe "Contraseña cambiada"

        vm.toggleCambioPassword()
        vm.onPasswordActualChange("clave123")
        vm.onPasswordNuevaChange("clave999")
        vm.onConfirmacionChange("clave999")
        e.apagarServidores()
        vm.cambiarPassword()
        vm.uiState.value.mensajeError.shouldNotBeNull()
    }

    @Test
    fun `la nueva clave no puede ser igual a la actual`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.onPasswordActualChange("clave123")
        vm.onPasswordNuevaChange("clave123")
        vm.onConfirmacionChange("clave123")
        vm.cambiarPassword()
        vm.uiState.value.passwordNuevaError shouldBe "La nueva contraseña debe ser distinta a la actual"
    }

    @Test
    fun `perfil sin sesion queda vacio`() = runTest {
        val e = Entorno().sembrar()
        val vm = PerfilViewModel(e.sesion, e.usuarioRepo, e.vibrador)
        vm.uiState.value.usuario.shouldBeNull()
        vm.uiState.value.hayCambios.shouldBeFalse()
    }

    // ---------- Main (pestañas + sincronización) ----------

    @Test
    fun `las pestanas siguen al usuario de la sesion`() = runTest {
        val e = Entorno().sembrar()
        val vm = MainViewModel(e.sesion, e.usuarioRepo, e.academicoRepo) { 42L }
        vm.uiState.value.pestanas shouldHaveSize 0
        e.entrarComo("profesor@docente.cl")
        vm.uiState.value.pestanas shouldBe listOf(Pestana.INICIO, Pestana.AVANCES, Pestana.INFORMES, Pestana.AJUSTES)
        vm.cerrarSesion()
        e.sesion.actual.shouldBeNull()
        vm.uiState.value.usuario.shouldBeNull()
    }

    @Test
    fun `correo que se sincroniza segun el rol`() = runTest {
        val e = Entorno().sembrar()
        val vm = MainViewModel(e.sesion, e.usuarioRepo, e.academicoRepo)
        vm.correoParaEntregas(Estudiante("a@emp.cl", "Ana")) shouldBe "a@emp.cl"
        vm.correoParaEntregas(Apoderado("p@apoderado.cl", "Pati", emailPupilo = "a@emp.cl")) shouldBe "a@emp.cl"
        vm.correoParaEntregas(Utp("u@utp.cl", "UTP")).shouldBeNull()
    }

    @Test
    fun `sincronizar como estudiante sube lo pendiente y baja sus entregas`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        e.apagarServidores()
        e.academicoRepo.entregarTarea("ana.garcia@emp.cl", "Ana García", "Matemática", "Unidad 1 · Números y Operaciones", "Tarea 1", "r", null, null)
        val vm = MainViewModel(e.sesion, e.usuarioRepo, e.academicoRepo) { 42L }
        vm.sincronizar(manual = true)
        vm.uiState.value.sinConexion.shouldBeTrue()
        vm.uiState.value.mensaje!! shouldContain "Sin conexión"
        vm.mensajeMostrado()

        e.prenderServidores()
        vm.sincronizar(manual = true)
        val s = vm.uiState.value
        s.enLinea.shouldBeTrue()
        s.ultimaSincronizacion shouldBe 42L
        s.mensaje!! shouldContain "1 cambios pendientes"
        e.academicoApi.entregas shouldHaveSize 1

        vm.sincronizar(manual = true)
        vm.uiState.value.mensaje shouldBe "Todo al día"
    }

    @Test
    fun `sincronizar como docente, admin y sin sesion`() = runTest {
        val e = Entorno().sembrar()
        val vm = MainViewModel(e.sesion, e.usuarioRepo, e.academicoRepo)
        vm.sincronizar() // sin sesión no hace nada
        vm.uiState.value.usuariosEnLinea.shouldBeNull()

        e.entrarComo("profesor@docente.cl")
        e.usuariosApi.agregar("Alumno Nuevo", "nuevo@emp.cl", com.example.aplic_movil_didact.domain.model.Rol.Estudiante)
        vm.sincronizar()
        e.usuarioDao.buscarPorEmail("nuevo@emp.cl").shouldNotBeNull()
        vm.uiState.value.mensaje.shouldBeNull() // automático: no molesta con mensajes

        e.entrarComo("admin@admin.cl")
        e.usuariosApi.cuentas.removeAll { it.dto.email == "utp@utp.cl" }
        vm.sincronizar(manual = true)
        e.usuarioDao.buscarPorEmail("utp@utp.cl").shouldBeNull()

        e.entrarComo("patricia.garcia@apoderado.cl")
        vm.sincronizar(manual = true)
        vm.uiState.value.enLinea.shouldBeTrue()
    }

    @Test
    fun `si un paso de la sincronizacion falla se avisa`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("utp@utp.cl")
        val api = object : com.example.aplic_movil_didact.data.remote.api.AcademicoApi by e.academicoApi {
            override suspend fun informes() =
                com.example.aplic_movil_didact.testutil.respuestaError<List<com.example.aplic_movil_didact.data.remote.dto.InformeDto>>(500, "x")
        }
        val repo = com.example.aplic_movil_didact.data.repository.AcademicoRepository(e.asignaturaDao, e.unidadDao, e.entregaDao, e.informeDao, api)
        val vm = MainViewModel(e.sesion, e.usuarioRepo, repo)
        vm.sincronizar(manual = true)
        vm.uiState.value.mensaje shouldBe "Se sincronizó con algunos errores"
    }
}
