package com.talentolocal.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

data class ComentarioResponse(
    val id: Long,
    val contenido: String,
    val autor: PerfilPublicoResponse,
    val fechaCreacion: Instant,
    val esPropio: Boolean,
    val puedeEliminar: Boolean
)

data class CrearComentarioRequest(
    @field:NotBlank(message = "El comentario no puede estar vacío")
    @field:Size(min = 2, max = 1000, message = "El comentario debe tener entre 2 y 1000 caracteres")
    val contenido: String
)
