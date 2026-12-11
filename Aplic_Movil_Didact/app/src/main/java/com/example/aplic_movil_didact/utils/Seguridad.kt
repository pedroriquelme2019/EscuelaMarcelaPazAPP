package com.example.aplic_movil_didact.utils

import java.security.MessageDigest

/**
 * En Room NO se guardan contraseñas en texto plano: se guarda un hash SHA-256
 * (con el correo como "sal"). Sirve para poder iniciar sesión sin conexión.
 * En el microservicio la contraseña se guarda con BCrypt.
 */
object Seguridad {
    fun hashPassword(password: String, email: String): String {
        val bytes = MessageDigest.getInstance("SHA-256")
            .digest("${Texto.normalizarCorreo(email)}:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun coincide(password: String, email: String, hashGuardado: String): Boolean =
        hashGuardado.isNotBlank() && hashPassword(password, email) == hashGuardado
}
