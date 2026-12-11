package com.example.aplic_movil_didact.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date

/** Una celda del calendario mensual. */
data class DiaCalendario(
    val dia: Int,
    val clave: String,
    val millis: Long,
    val esHoy: Boolean,
    val esFeriado: Boolean
)

/**
 * Lógica del calendario institucional (antes estaba dentro del Composable).
 * La pantalla solo dibuja lo que esto calcula, y así se puede probar.
 */
object CalendarioUtils {

    private val formatosEntrada = listOf("yyyy-MM-dd", "dd-MM-yyyy", "dd/MM/yyyy")

    /** Intenta leer la fecha en los formatos que puede mandar una API. */
    fun parsearFecha(texto: String): Calendar? {
        for (formato in formatosEntrada) {
            try {
                val parser = SimpleDateFormat(formato, LOCALE_CL).apply { isLenient = false }
                val fecha = parser.parse(texto.trim()) ?: continue
                return Calendar.getInstance().apply { time = fecha }
            } catch (_: Exception) {
                // se prueba el siguiente formato
            }
        }
        return null
    }

    fun claveFecha(fecha: Calendar): String = SimpleDateFormat("yyyy-MM-dd", LOCALE_CL).format(fecha.time)

    fun claveDeMillis(millis: Long): String = claveFecha(Calendar.getInstance().apply { timeInMillis = millis })

    /** Clave yyyy-MM-dd de un texto, o null si no se pudo leer. */
    fun claveDeTexto(texto: String): String? = parsearFecha(texto)?.let { claveFecha(it) }

    fun inicioDeMes(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.DAY_OF_MONTH, 1)
        set(Calendar.HOUR_OF_DAY, 12)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun sumarMeses(millis: Long, meses: Int): Long = Calendar.getInstance().apply {
        timeInMillis = inicioDeMes(millis)
        add(Calendar.MONTH, meses)
    }.timeInMillis

    fun nombreMes(millis: Long): String =
        SimpleDateFormat("MMMM yyyy", LOCALE_CL).format(Date(millis)).replaceFirstChar { it.uppercase() }

    fun nombreDia(millis: Long): String =
        SimpleDateFormat("EEEE d 'de' MMMM", LOCALE_CL).format(Date(millis)).replaceFirstChar { it.uppercase() }

    /**
     * Arma las 42 celdas (6 semanas) del mes que contiene [mesMillis], partiendo en LUNES.
     * Las celdas vacías van como null.
     */
    fun construirMes(mesMillis: Long, claveHoy: String, clavesFeriados: Set<String>): List<DiaCalendario?> {
        val primerDia = Calendar.getInstance().apply { timeInMillis = inicioDeMes(mesMillis) }
        val diasDelMes = primerDia.getActualMaximum(Calendar.DAY_OF_MONTH)
        // Calendar.DAY_OF_WEEK: domingo=1 ... sábado=7 -> lo pasamos a lunes=0 ... domingo=6
        val desplazamiento = (primerDia.get(Calendar.DAY_OF_WEEK) + 5) % 7

        val celdas = ArrayList<DiaCalendario?>(42)
        repeat(desplazamiento) { celdas.add(null) }
        for (dia in 1..diasDelMes) {
            val fecha = (primerDia.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, dia) }
            val clave = claveFecha(fecha)
            celdas.add(
                DiaCalendario(
                    dia = dia,
                    clave = clave,
                    millis = fecha.timeInMillis,
                    esHoy = clave == claveHoy,
                    esFeriado = clave in clavesFeriados
                )
            )
        }
        while (celdas.size < 42) celdas.add(null)
        return celdas
    }
}
