package com.example.aplic_movil_didact.domain.validacion

import com.example.aplic_movil_didact.domain.model.Rol
import com.example.aplic_movil_didact.utils.Notas

/**
 * Validaciones de formularios hechas desde la LÓGICA (no en la pantalla).
 *
 * Cada regla es una clase que hereda de ReglaValidacion y sobrescribe cumple().
 * Un Validador recibe una lista de reglas y las recorre sin saber cuál es cuál
 * (polimorfismo). Si una falla, devuelve su mensaje para mostrarlo bajo el campo.
 */
abstract class ReglaValidacion(val mensaje: String) {
    abstract fun cumple(valor: String): Boolean

    fun validar(valor: String): String? = if (cumple(valor)) null else mensaje
}

class Requerido(mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor.isNotBlank()
}

class LongitudMinima(private val minimo: Int, mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor.trim().length >= minimo
}

class LongitudMaxima(private val maximo: Int, mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor.trim().length <= maximo
}

class FormatoEmail(mensaje: String) : ReglaValidacion(mensaje) {
    private val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    override fun cumple(valor: String): Boolean = regex.matches(valor.trim())
}

/** El correo tiene que ser de alguno de los dominios del colegio. */
class DominioInstitucional(mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = Rol.desdeCorreo(valor) != null
}

/** Solo estudiantes y apoderados se pueden registrar solos (regla de negocio). */
class DominioAutoRegistro(mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = Rol.desdeCorreo(valor)?.puedeAutoRegistrarse == true
}

/** El correo tiene que corresponder a un rol específico (ej: el pupilo debe ser estudiante). */
class EsDeRol(private val rol: Rol, mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = Rol.desdeCorreo(valor) == rol
}

class SoloLetras(mensaje: String) : ReglaValidacion(mensaje) {
    private val regex = Regex("^[A-Za-zÁÉÍÓÚáéíóúÑñÜü' ]+$")
    override fun cumple(valor: String): Boolean = regex.matches(valor.trim())
}

/** Teléfono chileno opcional: vacío o 9 dígitos que parten con 9 (se aceptan +56 y espacios). */
class TelefonoChileno(mensaje: String) : ReglaValidacion(mensaje) {
    private val regex = Regex("^(\\+?56)?9\\d{8}$")
    override fun cumple(valor: String): Boolean =
        valor.isBlank() || regex.matches(valor.replace(" ", "").replace("-", ""))
}

class ConLetraYNumero(mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor.any { it.isLetter() } && valor.any { it.isDigit() }
}

/** Compara con otro campo (ej: confirmar contraseña). Se pasa una función para leer el valor actual. */
class IgualA(private val otroValor: () -> String, mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor == otroValor()
}

class CodigoNumerico(private val largo: Int, mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = valor.trim().length == largo && valor.trim().all { it.isDigit() }
}

/** Nota chilena 1.0 a 7.0 con punto y un decimal (usa la lógica de Notas). */
class NotaValida(mensaje: String) : ReglaValidacion(mensaje) {
    override fun cumple(valor: String): Boolean = Notas.parsear(valor) != null
}

/** Junta varias reglas y devuelve el PRIMER error encontrado, o null si el valor es válido. */
class Validador(private val reglas: List<ReglaValidacion>) {
    constructor(vararg reglas: ReglaValidacion) : this(reglas.toList())

    fun validar(valor: String): String? = reglas.firstNotNullOfOrNull { it.validar(valor) }

    fun esValido(valor: String): Boolean = validar(valor) == null
}
