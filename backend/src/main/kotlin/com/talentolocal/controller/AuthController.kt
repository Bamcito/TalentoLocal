package com.talentolocal.controller

import com.talentolocal.dto.AuthResponse
import com.talentolocal.dto.LoginRequest
import com.talentolocal.dto.RegisterRequest
import com.talentolocal.service.AuthService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Autenticación", description = "Registro e inicio de sesión con JWT")
class AuthController(
    private val authService: AuthService
) {

    @PostMapping("/register")
    @Operation(summary = "Registrar un usuario", description = "Crea una cuenta y devuelve un token JWT.")
    fun registrar(@Valid @RequestBody request: RegisterRequest): ResponseEntity<AuthResponse> =
        ResponseEntity.status(HttpStatus.CREATED).body(authService.registrar(request))

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Valida las credenciales y devuelve un token JWT.")
    fun iniciarSesion(@Valid @RequestBody request: LoginRequest): AuthResponse =
        authService.iniciarSesion(request)
}
