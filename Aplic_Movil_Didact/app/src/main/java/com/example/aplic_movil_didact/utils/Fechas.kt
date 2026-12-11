package com.example.aplic_movil_didact.utils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val LOCALE_CL: Locale = Locale("es", "CL")

/** Fecha y hora en formato chileno, ej: 07/12/2026 14:30 */
fun formatoFecha(millis: Long, zona: TimeZone = TimeZone.getDefault()): String =
    SimpleDateFormat("dd/MM/yyyy HH:mm", LOCALE_CL).apply { timeZone = zona }.format(Date(millis))

/** Solo la fecha, ej: 07/12/2026 */
fun formatoFechaCorta(millis: Long, zona: TimeZone = TimeZone.getDefault()): String =
    SimpleDateFormat("dd/MM/yyyy", LOCALE_CL).apply { timeZone = zona }.format(Date(millis))
