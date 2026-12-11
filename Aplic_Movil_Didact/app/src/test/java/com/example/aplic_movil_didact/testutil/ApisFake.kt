package com.example.aplic_movil_didact.testutil

import com.example.aplic_movil_didact.data.remote.api.AcademicoApi
import com.example.aplic_movil_didact.data.remote.api.FeriadosApi
import com.example.aplic_movil_didact.data.remote.api.UsuariosApi
import com.example.aplic_movil_didact.data.remote.dto.AsignaturaDto
import com.example.aplic_movil_didact.data.remote.dto.CalificacionRequest
import com.example.aplic_movil_didact.data.remote.dto.CambioPasswordRequest
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.EstadoRequest
import com.example.aplic_movil_didact.data.remote.dto.FeriadoDto
import com.example.aplic_movil_didact.data.remote.dto.FeriadosResponseDto
import com.example.aplic_movil_didact.data.remote.dto.InformeDto
import com.example.aplic_movil_didact.data.remote.dto.LoginRequest
import com.example.aplic_movil_didact.data.remote.dto.MensajeDto
import com.example.aplic_movil_didact.data.remote.dto.RecuperarRequest
import com.example.aplic_movil_didact.data.remote.dto.RecuperarResponse
import com.example.aplic_movil_didact.data.remote.dto.RegistroRequest
import com.example.aplic_movil_didact.data.remote.dto.RespuestaInformeRequest
import com.example.aplic_movil_didact.data.remote.dto.RestablecerRequest
import com.example.aplic_movil_didact.data.remote.dto.SaludDto
import com.example.aplic_movil_didact.data.remote.dto.UnidadDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioRequest
import com.example.aplic_movil_didact.domain.model.Rol
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import java.io.IOException

/** Respuesta de error con el mismo JSON que mandan los microservicios. */
fun <T> respuestaError(codigo: Int, mensaje: String): Response<T> =
    Response.error(codigo, """{"status":$codigo,"error":"error","mensaje":"$mensaje"}""".toResponseBody(null))

/** Simula ms-usuarios en memoria. caido = true -> se comporta como servidor apagado. */
class FakeUsuariosApi : UsuariosApi {
    var caido = false
    var codigoRecuperacion = "654321"
    /** Si tiene valor, las llamadas de escritura responden este código HTTP. */
    var errorForzado: Int? = null
    private var siguienteId = 100L

    data class Cuenta(val dto: UsuarioDto, val password: String)
    val cuentas = mutableListOf<Cuenta>()

    fun agregar(
        nombre: String, email: String, rol: Rol, password: String = "123456",
        emailPupilo: String? = null, curso: String? = null, telefono: String? = null
    ): UsuarioDto {
        val dto = UsuarioDto(id = siguienteId++, nombre = nombre, email = email, rol = rol.nombre, emailPupilo = emailPupilo,
            telefono = telefono, curso = curso ?: if (rol == Rol.Estudiante || rol == Rol.Docente) "2° Básico A" else null)
        cuentas.add(Cuenta(dto, password))
        return dto
    }

    private fun revisar() {
        if (caido) throw IOException("Servidor apagado")
    }

    override suspend fun salud(): Response<SaludDto> {
        revisar()
        return Response.success(SaludDto("ms-usuarios", "OK"))
    }

    override suspend fun login(body: LoginRequest): Response<UsuarioDto> {
        revisar()
        val cuenta = cuentas.firstOrNull { it.dto.email == body.email && it.password == body.password }
            ?: return respuestaError(401, "Correo o contraseña incorrectos")
        return Response.success(cuenta.dto)
    }

    override suspend fun registrar(body: RegistroRequest): Response<UsuarioDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        if (cuentas.any { it.dto.email == body.email }) return respuestaError(409, "El correo ya está registrado")
        val rol = Rol.desdeCorreo(body.email) ?: return respuestaError(400, "Dominio no válido")
        return Response.success(agregar(body.nombre, body.email, rol, body.password, body.emailPupilo, body.curso, body.telefono))
    }

    override suspend fun recuperar(body: RecuperarRequest): Response<RecuperarResponse> {
        revisar()
        if (cuentas.none { it.dto.email == body.email }) return respuestaError(404, "No existe una cuenta con ese correo")
        return Response.success(RecuperarResponse("Código enviado", codigoRecuperacion))
    }

    override suspend fun restablecer(body: RestablecerRequest): Response<MensajeDto> {
        revisar()
        if (body.codigo != codigoRecuperacion) return respuestaError(400, "Código incorrecto o vencido")
        val i = cuentas.indexOfFirst { it.dto.email == body.email }
        if (i < 0) return respuestaError(404, "No existe")
        cuentas[i] = cuentas[i].copy(password = body.nuevaPassword)
        return Response.success(MensajeDto("Contraseña actualizada"))
    }

    override suspend fun listar(rol: String?): Response<List<UsuarioDto>> {
        revisar()
        return Response.success(cuentas.map { it.dto }.filter { rol == null || it.rol == rol })
    }

    override suspend fun buscarPorEmail(email: String): Response<UsuarioDto> {
        revisar()
        val cuenta = cuentas.firstOrNull { it.dto.email == email } ?: return respuestaError(404, "No existe")
        return Response.success(cuenta.dto)
    }

    override suspend fun crear(body: UsuarioRequest): Response<UsuarioDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        if (cuentas.any { it.dto.email == body.email }) return respuestaError(409, "El correo ya está registrado")
        val rol = Rol.desdeNombre(body.rol) ?: return respuestaError(400, "Rol no válido")
        return Response.success(agregar(body.nombre, body.email, rol, body.password ?: "123456", body.emailPupilo, body.curso, body.telefono))
    }

    override suspend fun actualizar(id: Long, body: UsuarioRequest): Response<UsuarioDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val i = cuentas.indexOfFirst { it.dto.id == id }
        if (i < 0) return respuestaError(404, "No existe")
        val actual = cuentas[i]
        val dto = actual.dto.copy(
            nombre = body.nombre, email = body.email, rol = body.rol,
            telefono = body.telefono, curso = body.curso, emailPupilo = body.emailPupilo
        )
        cuentas[i] = Cuenta(dto, body.password ?: actual.password)
        return Response.success(dto)
    }

    override suspend fun eliminar(id: Long): Response<Unit> {
        revisar()
        if (cuentas.none { it.dto.id == id }) return respuestaError(404, "No existe")
        cuentas.removeAll { it.dto.id == id }
        return Response.success(Unit)
    }

    override suspend fun cambiarPassword(id: Long, body: CambioPasswordRequest): Response<MensajeDto> {
        revisar()
        val i = cuentas.indexOfFirst { it.dto.id == id }
        if (i < 0) return respuestaError(404, "No existe")
        if (cuentas[i].password != body.passwordActual) return respuestaError(401, "La contraseña actual no es correcta")
        cuentas[i] = cuentas[i].copy(password = body.passwordNueva)
        return Response.success(MensajeDto("Contraseña cambiada"))
    }
}

/** Simula ms-academico en memoria. */
class FakeAcademicoApi : AcademicoApi {
    var caido = false
    var errorForzado: Int? = null
    private var siguienteId = 500L
    val asignaturas = mutableListOf<AsignaturaDto>()
    val unidades = mutableListOf<UnidadDto>()
    val entregas = mutableListOf<EntregaDto>()
    val informes = mutableListOf<InformeDto>()

    private fun revisar() {
        if (caido) throw IOException("Servidor apagado")
    }

    fun agregarEntrega(dto: EntregaDto): EntregaDto {
        val conId = dto.copy(id = siguienteId++, fechaEntrega = dto.fechaEntrega ?: 1000L)
        entregas.add(conId)
        return conId
    }

    override suspend fun salud(): Response<SaludDto> {
        revisar()
        return Response.success(SaludDto("ms-academico", "OK"))
    }

    override suspend fun asignaturas(): Response<List<AsignaturaDto>> {
        revisar()
        return Response.success(asignaturas.toList())
    }

    override suspend fun cambiarEstadoAsignatura(id: Int, body: EstadoRequest): Response<AsignaturaDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val i = asignaturas.indexOfFirst { it.id == id }
        if (i < 0) return respuestaError(404, "No existe")
        asignaturas[i] = asignaturas[i].copy(habilitada = body.habilitada)
        return Response.success(asignaturas[i])
    }

    override suspend fun unidades(): Response<List<UnidadDto>> {
        revisar()
        return Response.success(unidades.toList())
    }

    override suspend fun cambiarEstadoUnidad(id: Int, body: EstadoRequest): Response<UnidadDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val i = unidades.indexOfFirst { it.id == id }
        if (i < 0) return respuestaError(404, "No existe")
        unidades[i] = unidades[i].copy(habilitada = body.habilitada)
        return Response.success(unidades[i])
    }

    override suspend fun entregas(email: String?): Response<List<EntregaDto>> {
        revisar()
        return Response.success(entregas.filter { email == null || it.estudianteEmail == email })
    }

    override suspend fun crearEntrega(body: EntregaDto): Response<EntregaDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val repetida = entregas.any {
            it.estudianteEmail == body.estudianteEmail && it.asignatura == body.asignatura &&
                it.unidadTitulo == body.unidadTitulo && it.tareaTitulo == body.tareaTitulo
        }
        if (repetida) return respuestaError(409, "La tarea ya fue entregada")
        return Response.success(agregarEntrega(body))
    }

    override suspend fun calificar(id: Long, body: CalificacionRequest): Response<EntregaDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val i = entregas.indexOfFirst { it.id == id }
        if (i < 0) return respuestaError(404, "No existe la entrega")
        entregas[i] = entregas[i].copy(calificacion = body.calificacion, observacion = body.observacion, estado = EntregaDto.ESTADO_CALIFICADA)
        return Response.success(entregas[i])
    }

    override suspend fun eliminarEntrega(id: Long): Response<Unit> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        if (entregas.none { it.id == id }) return respuestaError(404, "No existe la entrega")
        entregas.removeAll { it.id == id }
        return Response.success(Unit)
    }

    override suspend fun informes(): Response<List<InformeDto>> {
        revisar()
        return Response.success(informes.toList())
    }

    override suspend fun crearInforme(body: InformeDto): Response<InformeDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val creado = body.copy(id = siguienteId++, fechaSolicitud = body.fechaSolicitud ?: 1000L)
        informes.add(creado)
        return Response.success(creado)
    }

    override suspend fun responderInforme(id: Long, body: RespuestaInformeRequest): Response<InformeDto> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        val i = informes.indexOfFirst { it.id == id }
        if (i < 0) return respuestaError(404, "No existe el informe")
        informes[i] = informes[i].copy(contenido = body.contenido, respondidoPor = body.respondidoPor, fechaRespuesta = 2000L, enviado = true)
        return Response.success(informes[i])
    }

    override suspend fun eliminarInforme(id: Long): Response<Unit> {
        revisar()
        errorForzado?.let { return respuestaError(it, "Error forzado") }
        if (informes.none { it.id == id }) return respuestaError(404, "No existe el informe")
        informes.removeAll { it.id == id }
        return Response.success(Unit)
    }
}

/** Simula la API externa de feriados. */
class FakeFeriadosApi : FeriadosApi {
    var caido = false
    var respuestaRara = false
    var llamadas = 0
    val porAnio = mutableMapOf<Int, List<FeriadoDto>>()

    override suspend fun feriados(anio: Int): FeriadosResponseDto {
        llamadas++
        if (caido) throw IOException("Sin internet")
        if (respuestaRara) throw IllegalStateException("JSON inesperado")
        return FeriadosResponseDto("success", porAnio[anio])
    }
}
