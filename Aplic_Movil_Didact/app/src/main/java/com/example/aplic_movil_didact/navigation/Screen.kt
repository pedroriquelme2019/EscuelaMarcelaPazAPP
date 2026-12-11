package com.example.aplic_movil_didact.navigation

import android.net.Uri

/** Rutas de navegación de la app. */
sealed class Screen(val route: String) {

    // ---------- Navegación principal (antes de entrar) ----------
    data object Login : Screen("login")
    data object Registro : Screen("registro")
    data object Recuperar : Screen("recuperar?email={email}") {
        const val ARG_EMAIL = "email"
        fun conEmail(email: String) = "recuperar?email=${Uri.encode(email)}"
    }
    data object Main : Screen("main")

    // ---------- Dentro de la app (después del login) ----------
    /** Pestañas principales (se deslizan con un HorizontalPager). */
    data object Tabs : Screen("tabs")

    data object Asignatura : Screen("asignatura/{asignaturaId}/{asignaturaNombre}") {
        const val ARG_ID = "asignaturaId"
        const val ARG_NOMBRE = "asignaturaNombre"
        fun con(id: Int, nombre: String) = "asignatura/$id/${Uri.encode(nombre)}"
    }

    data object Tarea : Screen("tarea/{tareaTitulo}/{asignatura}/{unidad}") {
        const val ARG_TITULO = "tareaTitulo"
        const val ARG_ASIGNATURA = "asignatura"
        const val ARG_UNIDAD = "unidad"
        fun con(titulo: String, asignatura: String, unidad: String) =
            "tarea/${Uri.encode(titulo)}/${Uri.encode(asignatura)}/${Uri.encode(unidad)}"
    }

    /** Revisión de una tarea puntual (docente/UTP): quiénes la hicieron y sus notas. */
    data object Revisar : Screen("revisar/{tareaTitulo}/{asignatura}/{unidad}") {
        const val ARG_TITULO = "tareaTitulo"
        const val ARG_ASIGNATURA = "asignatura"
        const val ARG_UNIDAD = "unidad"
        fun con(titulo: String, asignatura: String, unidad: String) =
            "revisar/${Uri.encode(titulo)}/${Uri.encode(asignatura)}/${Uri.encode(unidad)}"
    }

    data object Perfil : Screen("perfil")

    companion object {
        /** Clave para devolver el correo al login (después de registrarse o recuperar la clave). */
        const val CLAVE_EMAIL_DEVUELTO = "emailDevuelto"
    }
}
