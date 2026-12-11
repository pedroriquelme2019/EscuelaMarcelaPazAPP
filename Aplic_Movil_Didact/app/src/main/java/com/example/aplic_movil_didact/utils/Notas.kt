package com.example.aplic_movil_didact.utils

import java.util.Locale

/** Utilidades para las notas (escala chilena 1.0 – 7.0). */
object Notas {
    const val APROBACION = 4.0f
<<<<<<< HEAD
    const val MINIMA = 1.0f
    const val MAXIMA = 7.0f

    /**
     * Siempre con PUNTO. Antes se usaba "%.1f".format(...) que toma
=======
<<<<<<< HEAD
    const val MINIMA = 1.0f
    const val MAXIMA = 7.0f

    /**
     * Siempre con PUNTO. Antes se usaba "%.1f".format(...) que toma
=======

    /**
     * Siempre con PUNTO (punto 8). Antes se usaba "%.1f".format(...) que toma
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
     * el idioma del teléfono, y en español-Chile mostraba "6,5".
     */
    fun formato(nota: Float): String = String.format(Locale.US, "%.1f", nota)

    fun promedio(notas: List<Float>): Float? = if (notas.isEmpty()) null else notas.average().toFloat()

<<<<<<< HEAD
=======
<<<<<<< HEAD
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    fun estaAprobada(nota: Float): Boolean = nota >= APROBACION

    /**
     * Float -> Double sin "basura" decimal: 6.8f.toDouble() da 6.800000190734863,
     * así que se pasa por el texto con un decimal ("6.8") antes de mandarlo al servidor.
     */
    fun aDouble(nota: Float): Double = formato(nota).toDouble()

<<<<<<< HEAD
=======
=======
>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
    /**
     * Limpia lo que escribe el docente: la coma se cambia por punto y se
     * descarta todo lo que no sea número o punto. Máximo 3 caracteres (ej: 6.5).
     */
    fun limpiarEntrada(texto: String): String {
        val conPunto = texto.replace(',', '.').filter { it.isDigit() || it == '.' }
        val unSoloPunto = if (conPunto.count { it == '.' } > 1)
            conPunto.substring(0, conPunto.indexOf('.', conPunto.indexOf('.') + 1))
        else conPunto
        return unSoloPunto.take(3)
    }

    /** Devuelve la nota si es válida (1.0 a 7.0, con punto y máximo un decimal). */
    fun parsear(texto: String): Float? {
<<<<<<< HEAD
        if (!Regex("^[1-7](\\.\\d)?$").matches(texto.trim())) return null
        val nota = texto.trim().toFloatOrNull() ?: return null
        return if (nota in MINIMA..MAXIMA) nota else null
    }
}
=======
<<<<<<< HEAD
        if (!Regex("^[1-7](\\.\\d)?$").matches(texto.trim())) return null
        val nota = texto.trim().toFloatOrNull() ?: return null
        return if (nota in MINIMA..MAXIMA) nota else null
    }
}
=======
        if (!Regex("^[1-7](\\.\\d)?$").matches(texto)) return null
        val nota = texto.toFloatOrNull() ?: return null
        return if (nota in 1f..7f) nota else null
    }
}

>>>>>>> 97dda63e879ec39c2da64eae190423bd17401d61
>>>>>>> fdc0e4a06338fd67955b9bfdbe13db134ed79c30
