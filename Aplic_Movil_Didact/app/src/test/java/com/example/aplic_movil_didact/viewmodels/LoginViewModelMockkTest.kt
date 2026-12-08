package com.example.aplic_movil_didact.viewmodels

import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.recursos.Vibrador
import com.example.aplic_movil_didact.testutil.MainDispatcherRule
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

/**
 * Las mismas reglas del login pero con MockK: aquí lo importante es verificar
 * CÓMO el ViewModel usa al repositorio (cuántas veces y con qué datos).
 */
class LoginViewModelMockkTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repo = mockk<UsuarioRepository>()
    private val vibrador = mockk<Vibrador>(relaxed = true)

    @Test
    fun `login valido llama una sola vez al repositorio con lo escrito`() = runTest {
        val ana = Estudiante("ana.garcia@emp.cl", "Ana García")
        coEvery { repo.login("ana.garcia@emp.cl", "123456") } returns Resultado.Exito(ana)
        val vm = LoginViewModel(repo, vibrador)

        vm.onEmailChange("ana.garcia@emp.cl")
        vm.onPasswordChange("123456")
        vm.login()

        coVerify(exactly = 1) { repo.login("ana.garcia@emp.cl", "123456") }
        verify(exactly = 0) { vibrador.vibrarError() }
        vm.uiState.value.usuarioLogueado shouldBe ana
    }

    @Test
    fun `si el formulario es invalido no se llama al repositorio y el telefono vibra`() = runTest {
        val vm = LoginViewModel(repo, vibrador)

        vm.onEmailChange("correo-malo")
        vm.login()

        coVerify(exactly = 0) { repo.login(any(), any()) }
        verify(exactly = 1) { vibrador.vibrarError() }
    }

    @Test
    fun `sin conexion se muestra un mensaje general`() = runTest {
        coEvery { repo.login(any(), any()) } returns Resultado.Error(AppException.SinConexion())
        val vm = LoginViewModel(repo, vibrador)

        vm.onEmailChange("ana.garcia@emp.cl")
        vm.onPasswordChange("123456")
        vm.login()

        vm.uiState.value.mensajeError shouldBe AppException.SinConexion().message
        verify(exactly = 1) { vibrador.vibrarError() }
    }
}
