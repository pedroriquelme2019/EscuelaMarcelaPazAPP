package com.example.aplic_movil_didact.domain.model

/**
 * Acciones que se pueden hacer dentro de la app.
 * Cada Rol tiene su propio set de permisos (ver Rol.kt), así la UI y los
 * ViewModels preguntan "¿puede hacer X?" en vez de comparar strings de rol.
 */
enum class Permiso {
    VER_ASIGNATURAS,
    ENTREGAR_TAREAS,
    VER_MIS_NOTAS,
    VER_NOTAS_PUPILO,
    REVISAR_ENTREGAS,
    CALIFICAR,
    DEVOLVER_ENTREGAS,
    VER_AVANCES,
    SOLICITAR_INFORMES,
    RESPONDER_INFORMES,
    HABILITAR_CONTENIDO,
    GESTIONAR_USUARIOS
}

/** Pestañas de la barra de abajo. Los íconos se ponen en la capa UI. */
enum class Pestana(val titulo: String) {
    INICIO("Inicio"),
    MIS_NOTAS("Mis notas"),
    PUPILO("Mi pupilo"),
    AVANCES("Avances"),
    INFORMES("Informes"),
    USUARIOS("Usuarios"),
    AJUSTES("Ajustes")
}
