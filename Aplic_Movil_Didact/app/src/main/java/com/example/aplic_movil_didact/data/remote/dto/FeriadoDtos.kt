package com.example.aplic_movil_didact.data.remote.dto

// API externa pública Boostr: https://api.boostr.cl/holidays/{año}.json
// Respuesta: { "status": "success", "data": [ { "date": "2026-09-18", "title": "...", ... } ] }

data class FeriadosResponseDto(
    val status: String = "",
    val data: List<FeriadoDto>? = null
)

data class FeriadoDto(
    val date: String = "",
    val title: String = "",
    val type: String? = null,
    val inalienable: Boolean = false,
    val extra: String? = null
)
