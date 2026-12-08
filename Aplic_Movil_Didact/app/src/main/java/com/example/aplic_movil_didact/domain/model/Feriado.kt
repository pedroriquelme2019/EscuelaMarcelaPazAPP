package com.example.aplic_movil_didact.domain.model

/** Feriado ya "limpio" para mostrarlo en el calendario (viene de la API externa Boostr). */
data class Feriado(
    val clave: String,      // fecha yyyy-MM-dd
    val titulo: String,
    val detalle: String
)
