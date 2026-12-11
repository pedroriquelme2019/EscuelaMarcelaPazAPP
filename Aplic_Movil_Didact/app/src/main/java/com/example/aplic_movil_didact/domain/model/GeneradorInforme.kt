package com.example.aplic_movil_didact.domain.model

import com.example.aplic_movil_didact.data.local.entity.EntregaEntity
import com.example.aplic_movil_didact.utils.Notas
import com.example.aplic_movil_didact.utils.formatoFecha

const val CURSO_COMPLETO = "Curso completo"

/**
 * Arma el borrador del informe pedagógico con los datos de entregas y notas.
 * El docente después agrega sus observaciones y lo envía a UTP.
 */
object GeneradorInforme {

    fun generar(
        asignatura: String,
        todasLasEntregas: List<EntregaEntity>,
        totalEstudiantes: Int,
        docente: String,
        fechaMillis: Long
    ): String {
        val esCursoCompleto = asignatura == CURSO_COMPLETO
        val entregas = if (esCursoCompleto) todasLasEntregas else todasLasEntregas.filter { it.asignatura == asignatura }

        val notas = entregas.mapNotNull { it.calificacion }
        val promedio = Notas.promedio(notas)
        val bajo4 = notas.count { !Notas.estaAprobada(it) }
        val pendientes = entregas.count { !it.calificada }
        val porTarea = entregas
            .groupBy { Triple(it.asignatura, it.unidadTitulo, it.tareaTitle) }
            .entries
            .sortedBy { "${it.key.first}|${it.key.second}|${it.key.third}" }
            .joinToString("\n") { (clave, lista) ->
                val prom = Notas.promedio(lista.mapNotNull { it.calificacion })
                val prefijo = if (esCursoCompleto) "${clave.first} / " else ""
                "- $prefijo${clave.second} / ${clave.third}: ${lista.size} de $totalEstudiantes entregaron" +
                    (prom?.let { ", promedio ${Notas.formato(it)}" } ?: ", sin notas todavía")
            }
        val necesitanApoyo = entregas
            .filter { it.calificacion != null && !Notas.estaAprobada(it.calificacion) }
            .map { it.estudianteNombre }
            .distinct()

        return buildString {
            appendLine("INFORME PEDAGÓGICO - $asignatura")
            appendLine("Docente: $docente")
            appendLine("Fecha: ${formatoFecha(fechaMillis)}")
            appendLine()
            appendLine("1. Resumen de entregas")
            appendLine("- Entregas recibidas: ${entregas.size}")
            appendLine("- Calificadas: ${notas.size} (por revisar: $pendientes)")
            appendLine("- Promedio: ${promedio?.let { Notas.formato(it) } ?: "sin notas todavía"}")
            appendLine("- Notas bajo 4.0: $bajo4")
            appendLine()
            appendLine("2. Detalle por tarea")
            appendLine(if (porTarea.isBlank()) "- Sin entregas registradas" else porTarea)
            appendLine()
            appendLine("3. Estudiantes que necesitan apoyo")
            appendLine(if (necesitanApoyo.isEmpty()) "- Ninguno por ahora" else necesitanApoyo.joinToString("\n") { "- $it" })
            appendLine()
            appendLine("4. Observaciones del docente")
            append("- ")
        }
    }
}
