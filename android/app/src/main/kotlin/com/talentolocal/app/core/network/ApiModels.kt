package com.talentolocal.app.core.network

import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    val token: String,
    val tipoToken: String = "Bearer",
    val expiraEn: Long,
    val usuario: Usuario
)

@Serializable
data class Usuario(
    val id: Long,
    val nombre: String,
    val correo: String? = null,
    val fotoUrl: String? = null,
    val biografia: String? = null,
    val institucion: String? = null,
    val carrera: String? = null,
    val ciudad: String? = null,
    val rol: String = "USUARIO",
    val activo: Boolean = true,
    val fechaRegistro: String? = null
)

@Serializable
data class PerfilPublico(
    val id: Long,
    val nombre: String,
    val fotoUrl: String? = null,
    val biografia: String? = null,
    val institucion: String? = null,
    val carrera: String? = null,
    val ciudad: String? = null,
    val fechaRegistro: String? = null
)

@Serializable
data class Categoria(
    val id: Long,
    val nombre: String,
    val descripcion: String? = null
)

@Serializable
data class Etiqueta(
    val id: Long,
    val nombre: String
)

@Serializable
data class PublicacionResumen(
    val id: Long,
    val autor: PerfilPublico,
    val titulo: String,
    val descripcion: String,
    val tipoContenido: String,
    val categoria: Categoria,
    val imagenUrl: String? = null,
    val enlaceExterno: String? = null,
    val etiquetas: List<Etiqueta> = emptyList(),
    val fechaPublicacion: String,
    val fechaActualizacion: String? = null,
    val cantidadMeGusta: Long = 0,
    val cantidadComentarios: Long = 0,
    val meGusta: Boolean = false,
    val guardado: Boolean = false
)

@Serializable
data class PublicacionDetalle(
    val id: Long,
    val autor: PerfilPublico,
    val titulo: String,
    val descripcion: String,
    val contenido: String,
    val tipoContenido: String,
    val categoria: Categoria,
    val imagenUrl: String? = null,
    val enlaceExterno: String? = null,
    val etiquetas: List<Etiqueta> = emptyList(),
    val estado: String = "ACTIVA",
    val fechaPublicacion: String,
    val fechaActualizacion: String? = null,
    val cantidadMeGusta: Long = 0,
    val cantidadComentarios: Long = 0,
    val meGusta: Boolean = false,
    val guardado: Boolean = false
)

@Serializable
data class Comentario(
    val id: Long,
    val contenido: String,
    val autor: PerfilPublico,
    val fechaCreacion: String,
    val esPropio: Boolean = false,
    val puedeEliminar: Boolean = false
)

@Serializable
data class InteraccionResponse(
    val activo: Boolean,
    val cantidad: Long
)

@Serializable
data class PageResponse<T>(
    val contenido: List<T>,
    val pagina: Int,
    val tamano: Int,
    val totalElementos: Long,
    val totalPaginas: Int,
    val ultima: Boolean
)

@Serializable
data class ErrorResponse(
    val fecha: String? = null,
    val estado: Int = 0,
    val error: String? = null,
    val mensaje: String? = null,
    val ruta: String? = null,
    val erroresCampo: Map<String, String>? = null
)

@Serializable
data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val correo: String,
    val password: String
)

@Serializable
data class ActualizarPerfilRequest(
    val nombre: String,
    val correo: String,
    val biografia: String? = null,
    val fotoUrl: String? = null,
    val institucion: String? = null,
    val carrera: String? = null,
    val ciudad: String? = null
)

@Serializable
data class CrearPublicacionRequest(
    val titulo: String,
    val descripcion: String,
    val contenido: String,
    val tipoContenido: String,
    val categoriaId: Long,
    val imagenUrl: String? = null,
    val enlaceExterno: String? = null,
    val etiquetas: List<String> = emptyList()
)

@Serializable
data class CrearComentarioRequest(
    val contenido: String
)

object TipoContenidoOpciones {
    val valores = listOf(
        "TRABAJO_ACADEMICO",
        "TALLER",
        "PROYECTO",
        "TUTORIAL",
        "APUNTES",
        "INVESTIGACION",
        "RECURSO_EDUCATIVO",
        "OTRO"
    )

    fun etiqueta(valor: String): String = when (valor) {
        "TRABAJO_ACADEMICO" -> "Trabajo académico"
        "TALLER" -> "Taller"
        "PROYECTO" -> "Proyecto"
        "TUTORIAL" -> "Tutorial"
        "APUNTES" -> "Apuntes"
        "INVESTIGACION" -> "Investigación"
        "RECURSO_EDUCATIVO" -> "Recurso educativo"
        else -> "Otro"
    }
}
