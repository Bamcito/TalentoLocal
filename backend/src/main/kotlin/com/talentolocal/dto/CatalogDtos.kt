package com.talentolocal.dto

data class CategoriaResponse(
    val id: Long,
    val nombre: String,
    val descripcion: String?
)

data class EtiquetaResponse(
    val id: Long,
    val nombre: String
)
