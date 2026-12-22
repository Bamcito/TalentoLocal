package com.talentolocal.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class RegisterRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(min = 2, max = 120, message = "El nombre debe tener entre 2 y 120 caracteres")
    val nombre: String,

    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    @field:Size(max = 180, message = "El correo es demasiado largo")
    val correo: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    @field:Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres")
    @field:Pattern(
        regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
        message = "La contraseña debe incluir al menos una letra y un número"
    )
    val password: String
)

data class LoginRequest(
    @field:NotBlank(message = "El correo es obligatorio")
    @field:Email(message = "El correo no tiene un formato válido")
    val correo: String,

    @field:NotBlank(message = "La contraseña es obligatoria")
    val password: String
)

data class AuthResponse(
    val token: String,
    val tipoToken: String = "Bearer",
    val expiraEn: Long,
    val usuario: UsuarioResponse
)
