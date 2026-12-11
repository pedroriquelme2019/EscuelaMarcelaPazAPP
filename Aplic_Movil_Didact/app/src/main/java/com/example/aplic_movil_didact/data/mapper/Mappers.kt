package com.example.aplic_movil_didact.data.mapper

import com.example.aplic_movil_didact.data.local.entity.AsignaturaEntity
import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.data.local.entity.InformeEntity
import com.example.aplic_movil_didact.data.local.entity.UnidadEntity
import com.example.aplic_movil_didact.data.local.entity.UsuarioEntity
import com.example.aplic_movil_didact.data.remote.dto.AsignaturaDto
import com.example.aplic_movil_didact.data.remote.dto.EntregaDto
import com.example.aplic_movil_didact.data.remote.dto.InformeDto
import com.example.aplic_movil_didact.data.remote.dto.UnidadDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioDto
import com.example.aplic_movil_didact.data.remote.dto.UsuarioRequest
import com.example.aplic_movil_didact.domain.model.Apoderado
import com.example.aplic_movil_didact.domain.model.Docente
import com.example.aplic_movil_didact.domain.model.Estudiante
import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.domain.model.Usuario
import com.example.aplic_movil_didact.domain.model.UsuarioFactory
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.utils.Texto

// Conversiones entre las 3 capas: DTO (red) <-> Entity (Room) <-> Dominio (lo que usa la app).

// ---------- Usuarios ----------

/** Devuelve null si el rol guardado no existe (dato corrupto). */
fun UsuarioEntity.aDominio(): Usuario? {
    val rolUsuario = Rol.desdeNombre(rol) ?: return null
    return UsuarioFactory.crear(
        rol = rolUsuario,
        email = email,
        nombre = nombre,
        telefono = telefono,
        fotoPath = fotoPath,
        remoteId = remoteId,
        curso = curso,
        emailPupilo = emailPupilo
    )
}

fun UsuarioDto.aEntity(passwordHash: String = "", fotoPath: String? = null): UsuarioEntity = UsuarioEntity(
    email = Texto.normalizarCorreo(email),
    remoteId = id,
    nombre = nombre,
    rol = Rol.desdeNombre(rol)?.nombre ?: rol,
    passwordHash = passwordHash,
    telefono = telefono.orEmpty(),
    curso = curso.orEmpty(),
    emailPupilo = emailPupilo.orEmpty(),
    fotoPath = fotoPath,
    pendiente = false
)

fun UsuarioEntity.aRequest(password: String? = null): UsuarioRequest = UsuarioRequest(
    nombre = nombre,
    email = email,
    rol = rol,
    password = password?.takeIf { it.isNotBlank() },
    telefono = telefono.ifBlank { null },
    curso = curso.ifBlank { null },
    emailPupilo = emailPupilo.ifBlank { null }
)

/** Pasa el usuario de la sesión a Entity (para guardar cambios del perfil). */
fun Usuario.aEntity(passwordHash: String, pendiente: Boolean): UsuarioEntity = UsuarioEntity(
    email = email,
    remoteId = remoteId,
    nombre = nombre,
    rol = rol.nombre,
    passwordHash = passwordHash,
    telefono = telefono,
    curso = when (this) {
        is Estudiante -> curso
        is Docente -> curso
        else -> ""
    },
    emailPupilo = if (this is Apoderado) emailPupilo else "",
    fotoPath = fotoPath,
    pendiente = pendiente
)

// ---------- Asignaturas / Unidades ----------

fun AsignaturaDto.aEntity(): AsignaturaEntity =
    AsignaturaEntity(id = id, nombre = nombre, descripcion = descripcion, habilitada = habilitada, pendiente = false)

fun UnidadDto.aEntity(): UnidadEntity =
    UnidadEntity(id = id, asignaturaId = asignaturaId, titulo = titulo, habilitada = habilitada, pendiente = false)

// ---------- Entregas ----------

/** Si el DTO no trae id (no debería pasar) se usa 0 y la entrega se descarta más arriba. */
fun EntregaDto.aEntity(fotoPath: String? = null, ahora: Long = System.currentTimeMillis()): EntregaEntity = EntregaEntity(
    id = id ?: 0L,
    estudianteEmail = Texto.normalizarCorreo(estudianteEmail),
    estudianteNombre = estudianteNombre.ifBlank { Texto.usuarioDeCorreo(estudianteEmail) },
    asignatura = asignatura,
    unidadTitulo = unidadTitulo,
    tareaTitle = tareaTitulo,
    respuestaTexto = respuestaTexto.orEmpty(),
    nombreArchivo = nombreArchivo,
    fotoPath = fotoPath,
    fechaEntrega = fechaEntrega ?: ahora,
    calificacion = calificacion?.toFloat(),
    observacion = observacion,
    calificada = calificacion != null || estado == EntregaDto.ESTADO_CALIFICADA,
    pendiente = false
)

/** Para el POST: si la entrega tiene id temporal (negativo) no se manda id. */
fun EntregaEntity.aDto(): EntregaDto = EntregaDto(
    id = id.takeIf { it > 0 },
    estudianteEmail = estudianteEmail,
    estudianteNombre = estudianteNombre,
    asignatura = asignatura,
    unidadTitulo = unidadTitulo,
    tareaTitulo = tareaTitle,
    respuestaTexto = respuestaTexto,
    nombreArchivo = nombreArchivo,
    fechaEntrega = fechaEntrega,
    calificacion = calificacion?.let { Notas.aDouble(it) },
    observacion = observacion,
    estado = if (calificada) EntregaDto.ESTADO_CALIFICADA else EntregaDto.ESTADO_ENTREGADA
)

fun EntregaEntity.estaSincronizada(): Boolean = id > 0 && !pendiente

// ---------- Informes ----------

fun InformeDto.aEntity(ahora: Long = System.currentTimeMillis()): InformeEntity = InformeEntity(
    id = id ?: 0L,
    asignatura = asignatura,
    indicaciones = indicaciones.orEmpty(),
    solicitadoPor = solicitadoPor,
    fechaSolicitud = fechaSolicitud ?: ahora,
    contenido = contenido,
    respondidoPor = respondidoPor,
    fechaRespuesta = fechaRespuesta,
    enviado = enviado,
    pendiente = false
)

fun InformeEntity.aDto(): InformeDto = InformeDto(
    id = id.takeIf { it > 0 },
    asignatura = asignatura,
    indicaciones = indicaciones,
    solicitadoPor = solicitadoPor,
    fechaSolicitud = fechaSolicitud,
    contenido = contenido,
    respondidoPor = respondidoPor,
    fechaRespuesta = fechaRespuesta,
    enviado = enviado
)
