package com.example.aplic_movil_didact.utils

object Texto {
    /** Cuenta palabras separadas por espacios/saltos de línea. */
    fun contarPalabras(texto: String): Int =
        if (texto.isBlank()) 0 else texto.trim().split(Regex("\\s+")).size

    /** "ana.garcia@emp.cl" -> "ana.garcia" (se usa cuando no hay nombre). */
    fun usuarioDeCorreo(email: String): String = email.substringBefore("@")

    /** Normaliza un correo para comparar/guardar: sin espacios y en minúscula. */
    fun normalizarCorreo(email: String): String = email.trim().lowercase()
}
