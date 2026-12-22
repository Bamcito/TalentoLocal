package com.talentolocal.dto

import com.talentolocal.domain.Rol
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.Instant

data class PerfilPublicoResponse(
    val id: Long,
    val nombre: String,
    val fotoUrl: String?,
    val biografia: String?,
    val institucion: String?,
    val carrera: String?,
    val ciudad: String?,
    val fechaRegistro: Instant
)

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val correo: String,
    val fotoUrl: String?,
    val biografia: String?,
    val institucion: String?,
    val carrera: String?,
    val ciudad: String?,
    val rol: Rol,
    val activo: Boolean,
    val fechaRegistro: Instant
)

data class ActualizarPerfilRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres")
    val nombre: String,

    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    @field:Size(max = 180, message = "El correo es demasiado largo")
    val correo: String,

    @field:Size(max = 500, message = "La biografía no puede superar 500 caracteres")
    val biografia: String? = null,

    @field:Size(max = 500, message = "La URL de la foto es demasiado larga")
    val fotoUrl: String? = null,

    @field:Size(max = 150, message = "La institución no puede superar 150 caracteres")
    val institucion: String? = null,

    @field:Size(max = 150, message = "La carrera no puede superar 150 caracteres")
    val carrera: String? = null,

    @field:Size(max = 100, message = "La ciudad no puede superar 100 caracteres")
    val ciudad: String? = null
)
