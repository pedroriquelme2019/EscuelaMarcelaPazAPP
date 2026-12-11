package com.example.aplic_movil_didact.viewmodels

import com.example.aplic_movil_didact.domain.model.Rol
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

/** Login, registro y recuperación de contraseña. */
class AuthViewModelsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    // ---------- Login ----------

    @Test
    fun `al escribir el correo se detecta el rol`() = runTest {
        val e = Entorno().sembrar()
        val vm = LoginViewModel(e.usuarioRepo, e.vibrador)
        vm.onEmailChange("profe@docente.cl")
        vm.uiState.value.rolDetectado shouldBe Rol.Docente
        vm.onEmailChange("x@gmail.com")
        vm.uiState.value.rolDetectado.shouldBeNull()
        vm.togglePasswordVisible()
        vm.uiState.value.passwordVisible.shouldBeTrue()
    }

    @Test
    fun `login con campos invalidos muestra errores por campo y vibra`() = runTest {
        val e = Entorno().sembrar()
        val vm = LoginViewModel(e.usuarioRepo, e.vibrador)
        vm.login()
        vm.uiState.value.emailError shouldBe "El correo es requerido"
        vm.uiState.value.passwordError shouldBe "La contraseña es requerida"
        vm.uiState.value.intentosFallidos shouldBe 1
        e.vibrador.errores shouldBe 1
        vm.onEmailChange("ana@emp.cl")
        vm.uiState.value.emailError.shouldBeNull()
        vm.onPasswordChange("123")
        vm.uiState.value.passwordError.shouldBeNull()
    }

    @Test
    fun `login correcto deja el usuario para navegar y limpia la clave`() = runTest {
        val e = Entorno().sembrar()
        val vm = LoginViewModel(e.usuarioRepo, e.vibrador)
        vm.onEmailChange("ana.garcia@emp.cl")
        vm.onPasswordChange("123456")
        vm.login()
        val estado = vm.uiState.value
        estado.usuarioLogueado.shouldNotBeNull().rol shouldBe Rol.Estudiante
        estado.password shouldBe ""
        estado.cargando.shouldBeFalse()
        vm.navegacionConsumida()
        vm.uiState.value.usuarioLogueado.shouldBeNull()
    }

    @Test
    fun `errores del servidor se muestran en el campo que corresponde`() = runTest {
        val e = Entorno().sembrar()
        val vm = LoginViewModel(e.usuarioRepo, e.vibrador)
        vm.onEmailChange("ana.garcia@emp.cl")
        vm.onPasswordChange("malaclave")
        vm.login()
        vm.uiState.value.passwordError shouldBe "Correo o contraseña incorrectos"

        val i = e.usuariosApi.cuentas.indexOfFirst { it.dto.email == "ana.garcia@emp.cl" }
        e.usuariosApi.cuentas[i] = e.usuariosApi.cuentas[i].copy(dto = e.usuariosApi.cuentas[i].dto.copy(rol = "UTP"))
        vm.onPasswordChange("123456")
        vm.login()
        vm.uiState.value.emailError!! shouldContain "no coincide"

        e.apagarServidores()
        vm.onEmailChange("nadie@emp.cl")
        vm.login()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        vm.mensajeMostrado()
        vm.uiState.value.mensajeError.shouldBeNull()
        e.vibrador.errores shouldBe 3
    }

    @Test
    fun `precargar correo y limpiar el formulario al cerrar sesion`() = runTest {
        val e = Entorno().sembrar()
        val vm = LoginViewModel(e.usuarioRepo, e.vibrador)
        vm.precargarEmail("")
        vm.uiState.value.email shouldBe ""
        vm.precargarEmail("ana.garcia@emp.cl")
        vm.uiState.value.email shouldBe "ana.garcia@emp.cl"
        vm.limpiar()
        vm.uiState.value shouldBe LoginUiState()
    }

    // ---------- Registro ----------

    private fun RegistroViewModel.llenar(email: String = "pedro.soto@emp.cl") {
        onNombreChange("Pedro Soto")
        onEmailChange(email)
        onTelefonoChange("912345678")
        onPasswordChange("clave123")
        onConfirmacionChange("clave123")
        onTerminosChange(true)
    }

    @Test
    fun `registro vacio muestra todos los errores juntos`() = runTest {
        val e = Entorno().sembrar()
        val vm = RegistroViewModel(e.usuarioRepo, e.vibrador)
        vm.registrar()
        val s = vm.uiState.value
        s.nombreError.shouldNotBeNull()
        s.emailError.shouldNotBeNull()
        s.passwordError.shouldNotBeNull()
        s.confirmacionError.shouldNotBeNull()
        s.terminosError.shouldNotBeNull()
        s.telefonoError.shouldBeNull()
        s.intentosFallidos shouldBe 1
        e.vibrador.errores shouldBe 1
    }

    @Test
    fun `registro correcto de estudiante`() = runTest {
        val e = Entorno().sembrar()
        val vm = RegistroViewModel(e.usuarioRepo, e.vibrador)
        vm.llenar()
        vm.togglePasswordVisible()
        vm.uiState.value.passwordVisible.shouldBeTrue()
        vm.uiState.value.esApoderado.shouldBeFalse()
        vm.registrar()
        vm.uiState.value.registrado shouldBe "pedro.soto@emp.cl"
        e.vibrador.exitos shouldBe 1
        vm.navegacionConsumida()
        vm.uiState.value.registrado.shouldBeNull()
    }

    @Test
    fun `el apoderado tiene que indicar un pupilo valido`() = runTest {
        val e = Entorno().sembrar()
        val vm = RegistroViewModel(e.usuarioRepo, e.vibrador)
        vm.llenar("luis@apoderado.cl")
        vm.uiState.value.esApoderado.shouldBeTrue()
        vm.validar().shouldBeFalse()
        vm.uiState.value.emailPupiloError shouldBe "Ingresa el correo de tu pupilo"
        vm.onEmailPupiloChange("juan.perez@emp.cl")
        vm.registrar()
        vm.uiState.value.registrado shouldBe "luis@apoderado.cl"
        e.usuarioDao.buscarPorEmail("luis@apoderado.cl")!!.emailPupilo shouldBe "juan.perez@emp.cl"
    }

    @Test
    fun `registro con correo repetido o sin conexion`() = runTest {
        val e = Entorno().sembrar()
        val vm = RegistroViewModel(e.usuarioRepo, e.vibrador)
        vm.llenar("ana.garcia@emp.cl")
        vm.registrar()
        vm.uiState.value.emailError shouldBe "El correo ya está registrado"
        e.apagarServidores()
        vm.onEmailChange("otra@emp.cl")
        vm.registrar()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        vm.mensajeMostrado()
        vm.uiState.value.mensajeError.shouldBeNull()
    }

    @Test
    fun `contrasenas distintas y terminos sin aceptar`() = runTest {
        val e = Entorno().sembrar()
        val vm = RegistroViewModel(e.usuarioRepo, e.vibrador)
        vm.llenar()
        vm.onConfirmacionChange("otra1234")
        vm.onTerminosChange(false)
        vm.validar().shouldBeFalse()
        vm.uiState.value.confirmacionError shouldBe "Las contraseñas no coinciden"
        vm.uiState.value.terminosError.shouldNotBeNull()
    }

    // ---------- Recuperar contraseña ----------

    @Test
    fun `recuperar envia el codigo por notificacion y luego cambia la clave`() = runTest {
        val e = Entorno().sembrar()
        val vm = RecuperarViewModel(e.usuarioRepo, e.notificador, e.vibrador)
        vm.precargarEmail("ana.garcia@emp.cl")
        vm.solicitarCodigo()
        vm.uiState.value.paso shouldBe PasoRecuperacion.RESTABLECER
        vm.uiState.value.codigoEnPantalla.shouldBeNull()
        e.notificador.enviadas shouldHaveSize 1
        e.notificador.enviadas.first().second shouldContain "654321"

        vm.onCodigoChange("65a43-21")
        vm.uiState.value.codigo shouldBe "654321"
        vm.onPasswordChange("nueva123")
        vm.onConfirmacionChange("nueva123")
        vm.togglePasswordVisible()
        vm.restablecer()
        vm.uiState.value.paso shouldBe PasoRecuperacion.LISTO
        e.usuariosApi.cuentas.first { it.dto.email == "ana.garcia@emp.cl" }.password shouldBe "nueva123"
        vm.mensajeMostrado()
        vm.uiState.value.mensajeInfo.shouldBeNull()
    }

    @Test
    fun `sin permiso de notificaciones el codigo se muestra en pantalla`() = runTest {
        val e = Entorno().sembrar()
        e.notificador.permitido = false
        val vm = RecuperarViewModel(e.usuarioRepo, e.notificador, e.vibrador)
        vm.onEmailChange("ana.garcia@emp.cl")
        vm.solicitarCodigo()
        vm.uiState.value.codigoEnPantalla shouldBe "654321"
        e.notificador.enviadas shouldHaveSize 0
        vm.volverAPedirCodigo()
        vm.uiState.value.paso shouldBe PasoRecuperacion.SOLICITAR
        vm.uiState.value.codigoEnPantalla.shouldBeNull()
    }

    @Test
    fun `recuperar con errores de validacion y del servidor`() = runTest {
        val e = Entorno().sembrar()
        val vm = RecuperarViewModel(e.usuarioRepo, e.notificador, e.vibrador)
        vm.solicitarCodigo()
        vm.uiState.value.emailError shouldBe "El correo es requerido"
        vm.onEmailChange("nadie@emp.cl")
        vm.solicitarCodigo()
        vm.uiState.value.emailError shouldBe "No existe una cuenta con ese correo"
        e.apagarServidores()
        vm.onEmailChange("ana.garcia@emp.cl")
        vm.solicitarCodigo()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        vm.precargarEmail("otro@emp.cl") // no pisa lo escrito
        vm.uiState.value.email shouldBe "ana.garcia@emp.cl"
    }

    @Test
    fun `restablecer con codigo malo o datos invalidos`() = runTest {
        val e = Entorno().sembrar()
        val vm = RecuperarViewModel(e.usuarioRepo, e.notificador, e.vibrador)
        vm.onEmailChange("ana.garcia@emp.cl")
        vm.solicitarCodigo()
        vm.restablecer()
        vm.uiState.value.codigoError.shouldNotBeNull()
        vm.uiState.value.passwordError.shouldNotBeNull()
        vm.uiState.value.confirmacionError.shouldNotBeNull()
        vm.onCodigoChange("000000")
        vm.onPasswordChange("nueva123")
        vm.onConfirmacionChange("nueva123")
        vm.restablecer()
        vm.uiState.value.codigoError shouldBe "Código incorrecto o vencido"
        e.apagarServidores()
        vm.onCodigoChange("654321")
        vm.restablecer()
        vm.uiState.value.mensajeError.shouldNotBeNull()
        vm.uiState.value.paso shouldBe PasoRecuperacion.RESTABLECER
    }
}
