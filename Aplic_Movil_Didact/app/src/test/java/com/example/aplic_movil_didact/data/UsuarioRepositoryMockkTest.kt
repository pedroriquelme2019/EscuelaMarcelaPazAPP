package com.example.aplic_movil_didact.data

import com.example.aplic_movil_didact.data.local.dao.UsuarioDao
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.remote.api.UsuariosApi
import com.example.aplic_movil_didact.data.remote.dto.LoginRequest
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.utils.Seguridad
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test
import retrofit2.Response
import java.io.IOException

/** Repositorio con DAO y API simulados con MockK. */
class UsuarioRepositoryMockkTest {

    private val dao = mockk<UsuarioDao>(relaxed = true)
    private val api = mockk<UsuariosApi>()
    private val sesion = SesionManager()
    private val repo = UsuarioRepository(dao, api, sesion)

    @Test
    fun `si el servidor no responde se valida contra Room`() = runTest {
        val correo = "profesor@docente.cl"
        coEvery { api.login(any()) } throws IOException("sin red")
        coEvery { dao.buscarPorEmail(correo) } returns UsuarioEntity(
            email = correo, nombre = "Profe", rol = "Docente",
            passwordHash = Seguridad.hashPassword("123456", correo)
        )

        val resultado = repo.login(correo, "123456")

        resultado.esExito shouldBe true
        coVerify(exactly = 1) { api.login(LoginRequest(correo, "123456")) }
        coVerify(exactly = 0) { dao.guardar(any()) }
        sesion.actual?.email shouldBe correo
    }

    @Test
    fun `eliminar usuario llama al DELETE con el id remoto y lo borra de Room`() = runTest {
        coEvery { api.eliminar(9L) } returns Response.success(Unit)
        val usuario = UsuarioEntity(email = "x@emp.cl", nombre = "X", rol = "Estudiante", remoteId = 9L)

        repo.eliminarUsuario(usuario).esExito shouldBe true

        coVerify(exactly = 1) { api.eliminar(9L) }
        coVerify(exactly = 1) { dao.eliminar("x@emp.cl") }
    }
}
