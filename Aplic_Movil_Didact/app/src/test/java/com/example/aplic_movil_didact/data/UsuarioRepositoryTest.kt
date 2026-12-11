package com.example.aplic_movil_didact.data

import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.remote.api.UsuariosApi
import com.example.aplic_movil_didact.data.remote.dto.RecuperarRequest
import com.example.aplic_movil_didact.data.remote.dto.RecuperarResponse
import com.example.aplic_movil_didact.data.repository.UsuarioRepository
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.DatosUsuario
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.testutil.Entorno
import com.example.aplic_movil_didact.utils.Seguridad
import io.kotest.matchers.booleans.shouldBeFalse
import io.kotest.matchers.booleans.shouldBeTrue
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.nulls.shouldBeNull
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Test
import retrofit2.Response

class UsuarioRepositoryTest {

    private fun <T> Resultado<T>.error(): AppException = shouldBeInstanceOf<Resultado.Error>().excepcion

    // ---------- Login ----------

    @Test
    fun `login con el servidor guarda el hash en Room y abre la sesion`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioDao.guardar(e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.copy(passwordHash = "", fotoPath = "/foto.jpg"))

        val r = e.usuarioRepo.login("  Ana.Garcia@emp.cl ", "123456")

        r.datosOrNull().shouldBeInstanceOf<Estudiante>().email shouldBe "ana.garcia@emp.cl"
        e.sesion.actual?.email shouldBe "ana.garcia@emp.cl"
        val local = e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl").shouldNotBeNull()
        Seguridad.coincide("123456", "ana.garcia@emp.cl", local.passwordHash).shouldBeTrue()
        local.fotoPath shouldBe "/foto.jpg" // la foto local no se pierde
        local.remoteId.shouldNotBeNull()
    }

    @Test
    fun `login con contrasena mala`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.login("ana.garcia@emp.cl", "malaclave").error().shouldBeInstanceOf<AppException.CredencialesInvalidas>()
        e.sesion.actual.shouldBeNull()
    }

    @Test
    fun `login con dominio que no es del colegio no llama al servidor`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.login("ana@gmail.com", "123456").error().shouldBeInstanceOf<AppException.DatosInvalidos>()
    }

    @Test
    fun `si el rol de la cuenta no calza con el dominio se rechaza`() = runTest {
        val e = Entorno().sembrar()
        val i = e.usuariosApi.cuentas.indexOfFirst { it.dto.email == "ana.garcia@emp.cl" }
        e.usuariosApi.cuentas[i] = e.usuariosApi.cuentas[i].copy(dto = e.usuariosApi.cuentas[i].dto.copy(rol = "Docente"))
        e.usuarioRepo.login("ana.garcia@emp.cl", "123456").error().shouldBeInstanceOf<AppException.SinPermiso>()
    }

    @Test
    fun `login sin conexion funciona con el hash guardado en Room`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        val r = e.usuarioRepo.login("profesor@docente.cl", "123456")
        r.shouldBeInstanceOf<Resultado.Exito<*>>().mensaje.shouldNotBeNull()
        e.sesion.actual?.rol shouldBe Rol.Docente
    }

    @Test
    fun `login sin conexion con clave mala, cuenta desconocida o rol cambiado`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        e.usuarioRepo.login("profesor@docente.cl", "otra123").error().shouldBeInstanceOf<AppException.CredencialesInvalidas>()
        e.usuarioRepo.login("nadie@emp.cl", "123456").error().shouldBeInstanceOf<AppException.SinConexion>()
        e.usuarioDao.guardar(e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.copy(rol = "Docente"))
        e.usuarioRepo.login("ana.garcia@emp.cl", "123456").error().shouldBeInstanceOf<AppException.SinPermiso>()
        e.usuarioDao.guardar(e.usuarioDao.buscarPorEmail("juan.perez@emp.cl")!!.copy(rol = "Rector"))
        e.usuarioRepo.login("juan.perez@emp.cl", "123456").error().shouldBeInstanceOf<AppException.SinPermiso>()
    }

    @Test
    fun `login conserva los cambios del perfil que estaban pendientes`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioDao.guardar(e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.copy(nombre = "Ana Editada", pendiente = true))
        e.usuarioRepo.login("ana.garcia@emp.cl", "123456")
        e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.nombre shouldBe "Ana Editada"
        e.sesion.actual?.nombre shouldBe "Ana Editada"
    }

    @Test
    fun `cuenta creada solo en Room entra sin conexion y luego cierra sesion`() = runTest {
        val e = Entorno().sembrar()
        e.apagarServidores()
        e.usuarioDao.guardar(UsuarioEntity(email = "x@emp.cl", nombre = "X", rol = "Estudiante",
            passwordHash = Seguridad.hashPassword("123456", "x@emp.cl")))
        e.usuarioRepo.login("x@emp.cl", "123456").esExito.shouldBeTrue()
        e.usuarioRepo.cerrarSesion()
        e.sesion.actual.shouldBeNull()
    }

    // ---------- Registro y recuperación ----------

    @Test
    fun `registro de estudiante crea la cuenta en el servidor y en Room`() = runTest {
        val e = Entorno().sembrar()
        val r = e.usuarioRepo.registrar("Pedro Soto", "Pedro.Soto@emp.cl", "clave123", "912345678", "")
        r.datosOrNull().shouldNotBeNull().email shouldBe "pedro.soto@emp.cl"
        e.usuariosApi.cuentas.any { it.dto.email == "pedro.soto@emp.cl" }.shouldBeTrue()
        e.usuarioDao.buscarPorEmail("pedro.soto@emp.cl").shouldNotBeNull().curso shouldBe "2° Básico A"
    }

    @Test
    fun `registro de apoderado guarda el pupilo`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.registrar("Luis Pérez", "luis@apoderado.cl", "clave123", "", "Juan.Perez@emp.cl").esExito.shouldBeTrue()
        e.usuarioDao.buscarPorEmail("luis@apoderado.cl")!!.emailPupilo shouldBe "juan.perez@emp.cl"
    }

    @Test
    fun `registro rechazado para docentes, correo repetido o sin conexion`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.registrar("Profe", "nuevo@docente.cl", "clave123", "", "").error().shouldBeInstanceOf<AppException.SinPermiso>()
        e.usuarioRepo.registrar("Ana", "ana.garcia@emp.cl", "clave123", "", "").error().shouldBeInstanceOf<AppException.Conflicto>()
        e.apagarServidores()
        e.usuarioRepo.registrar("Nuevo", "nuevo@emp.cl", "clave123", "", "").error().shouldBeInstanceOf<AppException.SinConexion>()
    }

    @Test
    fun `recuperar contrasena con codigo correcto actualiza servidor y hash local`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.solicitarCodigo("ana.garcia@emp.cl").datosOrNull() shouldBe "654321"
        e.usuarioRepo.restablecerPassword("ana.garcia@emp.cl", "654321", "nueva123").esExito.shouldBeTrue()
        e.usuariosApi.cuentas.first { it.dto.email == "ana.garcia@emp.cl" }.password shouldBe "nueva123"
        Seguridad.coincide("nueva123", "ana.garcia@emp.cl", e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.passwordHash).shouldBeTrue()
    }

    @Test
    fun `recuperar contrasena con errores`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.solicitarCodigo("nadie@emp.cl").error().shouldBeInstanceOf<AppException.NoEncontrado>()
        e.usuarioRepo.restablecerPassword("ana.garcia@emp.cl", "000000", "nueva123").error().shouldBeInstanceOf<AppException.DatosInvalidos>()
        // un servidor que responde OK pero sin código
        val apiSinCodigo = object : UsuariosApi by e.usuariosApi {
            override suspend fun recuperar(body: RecuperarRequest): Response<RecuperarResponse> =
                Response.success(RecuperarResponse("ok", null))
        }
        UsuarioRepository(e.usuarioDao, apiSinCodigo, e.sesion)
            .solicitarCodigo("ana.garcia@emp.cl").error().shouldBeInstanceOf<AppException.Desconocido>()
    }

    // ---------- Perfil ----------

    @Test
    fun `actualizar perfil con conexion sube los datos y actualiza la sesion`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.login("ana.garcia@emp.cl", "123456")
        val r = e.usuarioRepo.actualizarPerfil("Ana María García", "912345678", "/fotos/ana.jpg")
        r.datosOrNull().shouldNotBeNull().nombre shouldBe "Ana María García"
        e.sesion.actual?.fotoPath shouldBe "/fotos/ana.jpg"
        e.usuariosApi.cuentas.first { it.dto.email == "ana.garcia@emp.cl" }.dto.telefono shouldBe "912345678"
        e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.pendiente.shouldBeFalse()
    }

    @Test
    fun `actualizar perfil sin conexion queda pendiente y se sube despues`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        e.apagarServidores()
        val r = e.usuarioRepo.actualizarPerfil("Ana Offline", "", null)
        r.shouldBeInstanceOf<Resultado.Exito<*>>().mensaje.shouldNotBeNull()
        e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.pendiente.shouldBeTrue()

        e.usuarioRepo.sincronizarPendientes().error().shouldBeInstanceOf<AppException.SinConexion>()
        e.prenderServidores()
        e.usuarioRepo.sincronizarPendientes().datosOrNull() shouldBe 1
        e.usuariosApi.cuentas.first { it.dto.email == "ana.garcia@emp.cl" }.dto.nombre shouldBe "Ana Offline"
        e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.pendiente.shouldBeFalse()
    }

    @Test
    fun `si el servidor rechaza el perfil se deshace el cambio local`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        e.usuariosApi.errorForzado = 400
        e.usuarioRepo.actualizarPerfil("Otro Nombre", "", null).error().shouldBeInstanceOf<AppException.DatosInvalidos>()
        e.usuarioDao.buscarPorEmail("ana.garcia@emp.cl")!!.nombre shouldBe "Ana García"
    }

    @Test
    fun `perfil sin sesion o de una cuenta que no esta en Room`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.actualizarPerfil("X", "", null).error().shouldBeInstanceOf<AppException.SinPermiso>()
        e.usuarioRepo.cambiarPassword("a", "b").error().shouldBeInstanceOf<AppException.SinPermiso>()
        e.sesion.iniciar(Apoderado("patricia.garcia@apoderado.cl", "Patricia García", emailPupilo = "ana.garcia@emp.cl"))
        e.usuarioDao.eliminar("patricia.garcia@apoderado.cl")
        e.usuarioRepo.actualizarPerfil("Patricia Soto", "", null).esExito.shouldBeTrue()
        e.usuarioDao.buscarPorEmail("patricia.garcia@apoderado.cl")!!.emailPupilo shouldBe "ana.garcia@emp.cl"
    }

    @Test
    fun `cambiar contrasena`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("ana.garcia@emp.cl")
        e.usuarioRepo.cambiarPassword("malaclave", "nueva123").error().shouldBeInstanceOf<AppException.CredencialesInvalidas>()
        e.usuarioRepo.cambiarPassword("123456", "nueva123").esExito.shouldBeTrue()
        e.usuariosApi.cuentas.first { it.dto.email == "ana.garcia@emp.cl" }.password shouldBe "nueva123"
    }

    // ---------- Administrador ----------

    @Test
    fun `refrescar usuarios trae todo o solo un rol`() = runTest {
        val e = Entorno().sembrar()
        e.usuariosApi.agregar("Nuevo Alumno", "nuevo@emp.cl", Rol.Estudiante)
        e.usuarioRepo.refrescarUsuarios(Rol.Estudiante).datosOrNull() shouldBe 6
        e.usuarioRepo.observarEstudiantes().first() shouldHaveSize 6
        e.usuariosApi.cuentas.removeAll { it.dto.email == "utp@utp.cl" }
        e.usuarioRepo.refrescarUsuarios().datosOrNull() shouldBe 9
        e.usuarioDao.buscarPorEmail("utp@utp.cl").shouldBeNull()
        e.usuarioRepo.observarUsuarios().first() shouldHaveSize 9
        e.usuarioRepo.observarUsuario("Nuevo@emp.cl").first().shouldNotBeNull()
    }

    @Test
    fun `crear, editar y eliminar usuarios`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        val datos = DatosUsuario("Marta Rojas", "marta@docente.cl", Rol.Docente, curso = "3° Básico A")
        val creado = e.usuarioRepo.crearUsuario(datos, "clave123").datosOrNull().shouldNotBeNull()
        creado.rol shouldBe "Docente"
        e.usuarioRepo.crearUsuario(datos, "clave123").error().shouldBeInstanceOf<AppException.Conflicto>()

        val editado = e.usuarioRepo.editarUsuario(creado, datos.copy(nombre = "Marta Rojas Soto", email = "mrojas@docente.cl"), "otra123")
            .datosOrNull().shouldNotBeNull()
        editado.nombre shouldBe "Marta Rojas Soto"
        e.usuarioDao.buscarPorEmail("marta@docente.cl").shouldBeNull()
        e.usuariosApi.cuentas.first { it.dto.email == "mrojas@docente.cl" }.password shouldBe "otra123"

        e.usuarioRepo.eliminarUsuario(editado).esExito.shouldBeTrue()
        e.usuarioDao.buscarPorEmail("mrojas@docente.cl").shouldBeNull()
        e.usuariosApi.cuentas.none { it.dto.email == "mrojas@docente.cl" }.shouldBeTrue()
    }

    @Test
    fun `no se puede eliminar la propia cuenta y si ya no existe en el servidor igual se borra local`() = runTest {
        val e = Entorno().sembrar()
        e.entrarComo("admin@admin.cl")
        e.usuarioRepo.eliminarUsuario(e.usuarioDao.buscarPorEmail("admin@admin.cl")!!).error().shouldBeInstanceOf<AppException.SinPermiso>()
        val fantasma = UsuarioEntity(email = "fantasma@emp.cl", nombre = "Fantasma", rol = "Estudiante", remoteId = 9999)
        e.usuarioDao.guardar(fantasma)
        e.usuarioRepo.eliminarUsuario(fantasma).esExito.shouldBeTrue()
        e.usuarioDao.buscarPorEmail("fantasma@emp.cl").shouldBeNull()
    }

    @Test
    fun `editar busca el id remoto por correo si no lo tiene`() = runTest {
        val e = Entorno().sembrar()
        val sinId = e.usuarioDao.buscarPorEmail("juan.perez@emp.cl")!!
        sinId.remoteId.shouldBeNull()
        val r = e.usuarioRepo.editarUsuario(sinId, DatosUsuario("Juan Pablo Pérez", sinId.email, Rol.Estudiante, curso = "2° Básico A"), null)
        r.datosOrNull().shouldNotBeNull().remoteId.shouldNotBeNull()
        val noExiste = UsuarioEntity(email = "nadie@emp.cl", nombre = "Nadie", rol = "Estudiante")
        e.usuarioRepo.editarUsuario(noExiste, DatosUsuario("Nadie", noExiste.email, Rol.Estudiante), null)
            .error().shouldBeInstanceOf<AppException.NoEncontrado>()
    }

    @Test
    fun `servidor disponible`() = runTest {
        val e = Entorno().sembrar()
        e.usuarioRepo.servidorDisponible().shouldBeTrue()
        e.apagarServidores()
        e.usuarioRepo.servidorDisponible().shouldBeFalse()
    }
}
