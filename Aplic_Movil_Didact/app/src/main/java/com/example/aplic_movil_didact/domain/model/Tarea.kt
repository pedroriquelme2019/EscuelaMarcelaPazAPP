package com.example.aplic_movil_didact.domain.model

data class Tarea(val titulo: String, val descripcion: String)

/**
 * Catálogo de tareas de cada unidad (antes estaba metido dentro de SubjectScreen,
 * ahora vive en el dominio para que la UI solo lo muestre).
 */
object CatalogoTareas {

    private val tareasPorUnidad: Map<String, List<Tarea>> = mapOf(
        "Unidad 1 · Comprensión Lectora" to listOf(
            Tarea("Tarea 1", "Lee el texto y responde las preguntas de comprensión."),
            Tarea("Tarea 2", "Identifica la idea principal y las ideas secundarias del texto.")
        ),
        "Unidad 2 · Producción de Textos" to listOf(
            Tarea("Tarea 1", "Escribe un párrafo descriptivo sobre tu lugar favorito."),
            Tarea("Tarea 2", "Redacta una carta formal dirigida a tu director/a.")
        ),
        "Unidad 1 · Números y Operaciones" to listOf(
            Tarea("Tarea 1", "Resuelve las operaciones de suma y resta con números de tres cifras."),
            Tarea("Tarea 2", "Practica la tabla de multiplicar del 6 al 9.")
        ),
        "Unidad 2 · Geometría" to listOf(
            Tarea("Tarea 1", "Identifica y clasifica figuras geométricas planas."),
            Tarea("Tarea 2", "Calcula el perímetro de figuras rectangulares.")
        ),
        "Unidad 1 · El Cuerpo Humano" to listOf(
            Tarea("Tarea 1", "Nombra y ubica los principales órganos del cuerpo humano."),
            Tarea("Tarea 2", "Describe la función del sistema digestivo.")
        ),
        "Unidad 2 · Seres Vivos" to listOf(
            Tarea("Tarea 1", "Clasifica animales según su tipo de alimentación."),
            Tarea("Tarea 2", "Observa y describe una planta de tu entorno.")
        ),
        "Unidad 1 · Chile en el Tiempo" to listOf(
            Tarea("Tarea 1", "Ordena los eventos históricos en una línea de tiempo."),
            Tarea("Tarea 2", "Describe cómo era la vida de los pueblos originarios de Chile.")
        ),
        "Unidad 2 · Geografía de Chile" to listOf(
            Tarea("Tarea 1", "Identifica las regiones de Chile en un mapa."),
            Tarea("Tarea 2", "Nombra las principales características del relieve chileno.")
        )
    )

    /** Si la unidad no tiene tareas definidas, devuelve lista vacía. */
    fun tareasDe(unidadTitulo: String): List<Tarea> = tareasPorUnidad[unidadTitulo].orEmpty()

    fun totalTareas(): Int = tareasPorUnidad.values.sumOf { it.size }
}
