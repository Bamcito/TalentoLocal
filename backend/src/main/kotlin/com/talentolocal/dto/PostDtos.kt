package com.talentolocal.dto

import com.talentolocal.domain.TipoContenido
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.time.Instant

data class PublicacionResumenResponse(
    val id: Long,
    val autor: PerfilPublicoResponse,
    val titulo: String,
    val descripcion: String,
    val tipoContenido: TipoContenido,
    val categoria: CategoriaResponse,
    val imagenUrl: String?,
    val enlaceExterno: String?,
    val etiquetas: List<EtiquetaResponse>,
    val fechaPublicacion: Instant,
    val fechaActualizacion: Instant,
    val cantidadMeGusta: Long,
    val cantidadComentarios: Long,
    val meGusta: Boolean,
    val guardado: Boolean
)

data class PublicacionDetalleResponse(
    val id: Long,
    val autor: PerfilPublicoResponse,
    val titulo: String,
    val descripcion: String,
    val contenido: String,
    val tipoContenido: TipoContenido,
    val categoria: CategoriaResponse,
    val imagenUrl: String?,
    val enlaceExterno: String?,
    val etiquetas: List<EtiquetaResponse>,
    val estado: String,
    val fechaPublicacion: Instant,
    val fechaActualizacion: Instant,
    val cantidadMeGusta: Long,
    val cantidadComentarios: Long,
    val meGusta: Boolean,
    val guardado: Boolean
)

data class CrearPublicacionRequest(
    @field:NotBlank(message = "El título es obligatorio")
    @field:Size(min = 5, max = 200, message = "El título debe tener entre 5 y 200 caracteres")
    val titulo: String,

    @field:NotBlank(message = "La descripción es obligatoria")
    @field:Size(min = 10, max = 500, message = "La descripción debe tener entre 10 y 500 caracteres")
    val descripcion: String,

    @field:NotBlank(message = "El contenido es obligatorio")
    @field:Size(min = 20, max = 50000, message = "El contenido debe tener entre 20 y 50000 caracteres")
    val contenido: String,

    @field:NotNull(message = "El tipo de contenido es obligatorio")
    val tipoContenido: TipoContenido?,

    @field:NotNull(message = "La categoría es obligatoria")
    @field:Positive(message = "La categoría no es válida")
    val categoriaId: Long?,

    @field:Size(max = 500, message = "La URL de imagen es demasiado larga")
    val imagenUrl: String? = null,

    @field:Size(max = 500, message = "El enlace externo es demasiado largo")
    val enlaceExterno: String? = null,

    @field:Size(max = 8, message = "Puede agregar como máximo 8 etiquetas")
    val etiquetas: List<@Size(max = 40, message = "Cada etiqueta admite máximo 40 caracteres") String> = emptyList()
)

data class InteraccionResponse(
    val activo: Boolean,
    val cantidad: Long
)

data class ActualizarEstadoRequest(
    @field:NotBlank(message = "El estado es obligatorio")
    val estado: String
)
