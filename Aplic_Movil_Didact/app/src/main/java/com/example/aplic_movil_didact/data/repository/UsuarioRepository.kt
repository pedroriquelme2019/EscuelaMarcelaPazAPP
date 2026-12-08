package com.example.aplic_movil_didact.data.repository

import com.example.aplic_movil_didact.data.local.dao.UsuarioDao
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.mapper.aDominio
import com.example.aplic_movil_didact.data.mapper.aEntity
import com.example.aplic_movil_didact.data.mapper.aRequest
import com.example.aplic_movil_didact.data.remote.LlamadaApi
import com.example.aplic_movil_didact.data.remote.api.UsuariosApi
import com.example.aplic_movil_didact.data.remote.dto.CambioPasswordRequest
import com.example.aplic_movil_didact.data.remote.dto.LoginRequest
import com.example.aplic_movil_didact.data.remote.dto.RecuperarRequest
import com.example.aplic_movil_didact.data.remote.dto.RegistroRequest
import com.example.aplic_movil_didact.data.remote.dto.RestablecerRequest
import com.example.aplic_movil_didact.data.remote.dto.UsuarioRequest
import com.example.aplic_movil_didact.data.session.SesionManager
import com.example.aplic_movil_didact.domain.error.AppException
import com.example.aplic_movil_didact.domain.model.CURSO_POR_DEFECTO
import com.example.aplic_movil_didact.domain.model.DatosUsuario
import com.example.aplic_movil_didact.domain.model.Resultado
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.utils.Seguridad
import com.example.aplic_movil_didact.utils.Texto
import kotlinx.coroutines.flow.Flow

/**
 * Todo lo de cuentas de usuario: login, registro, recuperar contraseña, perfil
 * y el CRUD del administrador.
 *
 * - Microservicio ms-usuarios = fuente de verdad (lo comparten todos los teléfonos).
 * - Room = caché local: permite entrar sin conexión con una cuenta que ya entró antes.
 */
class UsuarioRepository(
    private val usuarioDao: UsuarioDao,
    private val api: UsuariosApi,
    private val sesion: SesionManager
) {

    // ---------- Lectura (Room) ----------

    fun observarUsuarios(): Flow<List<UsuarioEntity>> = usuarioDao.observarTodos()

    fun observarEstudiantes(): Flow<List<UsuarioEntity>> = usuarioDao.observarPorRol(Rol.Estudiante.nombre)

    fun observarUsuario(email: String): Flow<UsuarioEntity?> =
        usuarioDao.observarPorEmail(Texto.normalizarCorreo(email))

    // ---------- Login ----------

    suspend fun login(email: String, password: String): Resultado<Usuario> {
        val correo = Texto.normalizarCorreo(email)
        val rolPorDominio = Rol.desdeCorreo(correo)
            ?: return Resultado.Error(AppException.DatosInvalidos("Usa tu correo del colegio (${Rol.dominiosValidos()})"))

        return try {
            val dto = LlamadaApi.ejecutar { api.login(LoginRequest(correo, password)) }
            // Se verifica el atributo "rol" de la cuenta contra el dominio del correo
            if (Rol.desdeNombre(dto.rol) != rolPorDominio) {
                return Resultado.Error(AppException.SinPermiso(MENSAJE_ROL_NO_COINCIDE))
            }
            val hash = Seguridad.hashPassword(password, correo)
            val local = usuarioDao.buscarPorEmail(correo)
            val entity = if (local?.pendiente == true) {
                // hay cambios del perfil hechos sin conexión: se conservan
                local.copy(remoteId = dto.id, passwordHash = hash)
            } else {
                dto.aEntity(passwordHash = hash, fotoPath = local?.fotoPath)
            }
            usuarioDao.guardar(entity)
            abrirSesion(entity, null)
        } catch (e: AppException.SinConexion) {
            loginSinConexion(correo, password, rolPorDominio)
        } catch (e: AppException) {
            Resultado.Error(e)
        }
    }

    /** Si el microservicio no responde, se valida contra el hash guardado en Room. */
    private suspend fun loginSinConexion(correo: String, password: String, rolPorDominio: Rol): Resultado<Usuario> {
        val local = usuarioDao.buscarPorEmail(correo)
            ?: return Resultado.Error(
                AppException.SinConexion("Sin conexión con el servidor y esta cuenta nunca ha entrado en este teléfono")
            )
        if (!Seguridad.coincide(password, correo, local.passwordHash)) {
            return Resultado.Error(AppException.CredencialesInvalidas())
        }
        if (Rol.desdeNombre(local.rol) != rolPorDominio) {
            return Resultado.Error(AppException.SinPermiso(MENSAJE_ROL_NO_COINCIDE))
        }
        return abrirSesion(local, "Entraste sin conexión: verás lo guardado en el teléfono")
    }

    private fun abrirSesion(entity: UsuarioEntity, mensaje: String?): Resultado<Usuario> {
        val usuario = entity.aDominio()
            ?: return Resultado.Error(AppException.DatosInvalidos("La cuenta tiene un rol desconocido"))
        sesion.iniciar(usuario)
        return Resultado.Exito(usuario, mensaje)
    }

    fun cerrarSesion() = sesion.cerrar()

    // ---------- Registro y recuperación (necesitan el servidor) ----------

    suspend fun registrar(
        nombre: String,
        email: String,
        password: String,
        telefono: String,
        emailPupilo: String
    ): Resultado<UsuarioEntity> {
        val correo = Texto.normalizarCorreo(email)
        val rol = Rol.desdeCorreo(correo)
        if (rol == null || !rol.puedeAutoRegistrarse) {
            return Resultado.Error(AppException.SinPermiso("Solo estudiantes y apoderados pueden registrarse"))
        }
        return capturar("Cuenta creada. Ya puedes iniciar sesión.") {
            val request = RegistroRequest(
                nombre = nombre.trim(),
                email = correo,
                password = password,
                telefono = telefono.trim().ifBlank { null },
                curso = if (rol == Rol.Estudiante) CURSO_POR_DEFECTO else null,
                emailPupilo = if (rol == Rol.Apoderado) Texto.normalizarCorreo(emailPupilo) else null
            )
            val dto = LlamadaApi.ejecutar { api.registrar(request) }
            val entity = dto.aEntity(passwordHash = Seguridad.hashPassword(password, correo))
            usuarioDao.guardar(entity)
            entity
        }
    }

    /** Pide un código de 6 dígitos. Se devuelve para mostrarlo en una notificación (simula el correo). */
    suspend fun solicitarCodigo(email: String): Resultado<String> = capturar {
        val respuesta = LlamadaApi.ejecutar { api.recuperar(RecuperarRequest(Texto.normalizarCorreo(email))) }
        respuesta.codigo ?: throw AppException.Desconocido("El servidor no envió el código")
    }

    suspend fun restablecerPassword(email: String, codigo: String, nuevaPassword: String): Resultado<Unit> {
        val correo = Texto.normalizarCorreo(email)
        return capturar("Contraseña actualizada. Ya puedes iniciar sesión.") {
            LlamadaApi.ejecutar { api.restablecer(RestablecerRequest(correo, codigo.trim(), nuevaPassword)) }
            actualizarHashLocal(correo, nuevaPassword)
        }
    }

    // ---------- Perfil propio ----------

    /**
     * Se guarda SIEMPRE en Room (así la foto y los cambios no se pierden) y se intenta
     * subir al servidor. Si no hay conexión queda "pendiente" y se sube después.
     */
    suspend fun actualizarPerfil(nombre: String, telefono: String, fotoPath: String?): Resultado<Usuario> {
        val actual = sesion.actual ?: return Resultado.Error(AppException.SinPermiso("No hay sesión iniciada"))
        val anterior = usuarioDao.buscarPorEmail(actual.email)
            ?: actual.aEntity(passwordHash = "", pendiente = false)
        val editado = anterior.copy(
            nombre = nombre.trim(),
            telefono = telefono.trim(),
            fotoPath = fotoPath,
            pendiente = true
        )
        usuarioDao.guardar(editado)

        val mensaje = try {
            usuarioDao.guardar(subirPerfil(editado))
            "Perfil actualizado"
        } catch (e: AppException.SinConexion) {
            MENSAJE_PENDIENTE
        } catch (e: AppException) {
            usuarioDao.guardar(anterior) // el servidor lo rechazó: se deshace
            return Resultado.Error(e)
        }

        val guardado = usuarioDao.buscarPorEmail(actual.email) ?: editado
        val usuario = guardado.aDominio()
            ?: return Resultado.Error(AppException.DatosInvalidos("La cuenta tiene un rol desconocido"))
        sesion.actualizar(usuario)
        return Resultado.Exito(usuario, mensaje)
    }

    suspend fun cambiarPassword(passwordActual: String, passwordNueva: String): Resultado<Unit> {
        val usuario = sesion.actual ?: return Resultado.Error(AppException.SinPermiso("No hay sesión iniciada"))
        return capturar("Contraseña cambiada") {
            val id = idRemoto(usuario.remoteId, usuario.email)
            LlamadaApi.ejecutar { api.cambiarPassword(id, CambioPasswordRequest(passwordActual, passwordNueva)) }
            actualizarHashLocal(usuario.email, passwordNueva)
        }
    }

    // ---------- CRUD del administrador ----------

    /** Baja la lista de usuarios del servidor. Si se pasa un rol, solo actualiza ese rol en la caché. */
    suspend fun refrescarUsuarios(rol: Rol? = null): Resultado<Int> = capturar {
        val lista = LlamadaApi.ejecutar { api.listar(rol?.nombre) }
        val entidades = lista.map { it.aEntity() }
        if (rol == null) usuarioDao.reemplazarDesdeServidor(entidades)
        else usuarioDao.reemplazarRolDesdeServidor(rol.nombre, entidades)
        lista.size
    }

    suspend fun crearUsuario(datos: DatosUsuario, password: String): Resultado<UsuarioEntity> =
        capturar("Usuario creado") {
            val dto = LlamadaApi.ejecutar { api.crear(datos.aRequest(password)) }
            val entity = dto.aEntity()
            usuarioDao.guardar(entity)
            entity
        }

    suspend fun editarUsuario(original: UsuarioEntity, datos: DatosUsuario, nuevaPassword: String?): Resultado<UsuarioEntity> =
        capturar("Usuario actualizado") {
            val id = idRemoto(original.remoteId, original.email)
            val dto = LlamadaApi.ejecutar { api.actualizar(id, datos.aRequest(nuevaPassword)) }
            val entity = dto.aEntity(passwordHash = original.passwordHash, fotoPath = original.fotoPath)
            if (entity.email != original.email) usuarioDao.eliminar(original.email)
            usuarioDao.guardar(entity)
            entity
        }

    suspend fun eliminarUsuario(usuario: UsuarioEntity): Resultado<Unit> {
        if (sesion.actual?.email == usuario.email) {
            return Resultado.Error(AppException.SinPermiso("No puedes eliminar tu propia cuenta"))
        }
        return capturar("Usuario eliminado") {
            try {
                val id = idRemoto(usuario.remoteId, usuario.email)
                LlamadaApi.ejecutarSinCuerpo { api.eliminar(id) }
            } catch (e: AppException.NoEncontrado) {
                // ya no estaba en el servidor: igual se borra de la caché
            }
            usuarioDao.eliminar(usuario.email)
        }
    }

    // ---------- Sincronización ----------

    /** Sube los perfiles que se editaron sin conexión. Devuelve cuántos se subieron. */
    suspend fun sincronizarPendientes(): Resultado<Int> = capturar {
        var subidos = 0
        for (pendiente in usuarioDao.obtenerPendientes()) {
            usuarioDao.guardar(subirPerfil(pendiente))
            subidos++
        }
        subidos
    }

    suspend fun servidorDisponible(): Boolean =
        try {
            LlamadaApi.ejecutar { api.salud() }
            true
        } catch (e: AppException) {
            false
        }

    // ---------- Ayudantes ----------

    private suspend fun subirPerfil(entity: UsuarioEntity): UsuarioEntity {
        val id = idRemoto(entity.remoteId, entity.email)
        val dto = LlamadaApi.ejecutar { api.actualizar(id, entity.aRequest()) }
        return dto.aEntity(passwordHash = entity.passwordHash, fotoPath = entity.fotoPath)
    }

    /** Si no tenemos el id del servidor (ej: entró sin conexión), se busca por correo. */
    private suspend fun idRemoto(remoteId: Long?, email: String): Long =
        remoteId ?: LlamadaApi.ejecutar { api.buscarPorEmail(email) }.id
            ?: throw AppException.NoEncontrado("La cuenta no existe en el servidor")

    private suspend fun actualizarHashLocal(email: String, password: String) {
        usuarioDao.buscarPorEmail(email)?.let {
            usuarioDao.guardar(it.copy(passwordHash = Seguridad.hashPassword(password, email)))
        }
    }

    private fun DatosUsuario.aRequest(password: String?): UsuarioRequest = UsuarioRequest(
        nombre = nombre.trim(),
        email = Texto.normalizarCorreo(email),
        rol = rol.nombre,
        password = password?.takeIf { it.isNotBlank() },
        telefono = telefono.trim().ifBlank { null },
        curso = curso.trim().ifBlank { null },
        emailPupilo = emailPupilo.trim().lowercase().ifBlank { null }
    )

    companion object {
        const val MENSAJE_ROL_NO_COINCIDE = "El rol de la cuenta no coincide con el dominio del correo"
    }
}
