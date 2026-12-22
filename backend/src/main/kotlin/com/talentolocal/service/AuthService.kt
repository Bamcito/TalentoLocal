package com.talentolocal.service

import com.talentolocal.common.ConflictException
import com.talentolocal.common.ForbiddenException
import com.talentolocal.domain.Rol
import com.talentolocal.domain.Usuario
import com.talentolocal.dto.AuthResponse
import com.talentolocal.dto.LoginRequest
import com.talentolocal.dto.RegisterRequest
import com.talentolocal.repository.UsuarioRepository
import com.talentolocal.security.JwtService
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AuthService(
    private val usuarioRepository: UsuarioRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService
) {

    @Transactional
    fun registrar(request: RegisterRequest): AuthResponse {
        val correo = request.correo.trim().lowercase()
        if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
            throw ConflictException("Ya existe una cuenta registrada con ese correo")
        }

        val usuario = Usuario(
            nombre = request.nombre.trim(),
            correo = correo,
            passwordHash = passwordEncoder.encode(request.password),
            rol = Rol.USUARIO,
            activo = true
        )
        val guardado = usuarioRepository.save(usuario)
        return respuestaAutenticacion(guardado)
    }

    @Transactional(readOnly = true)
    fun iniciarSesion(request: LoginRequest): AuthResponse {
        val usuario = usuarioRepository.findByCorreoIgnoreCase(request.correo.trim())
            .orElseThrow { BadCredentialsException("Credenciales inválidas") }

        if (!usuario.activo) {
            throw ForbiddenException("La cuenta está desactivada. Contacte a la administración.")
        }
        if (!passwordEncoder.matches(request.password, usuario.passwordHash)) {
            throw BadCredentialsException("Credenciales inválidas")
        }
        return respuestaAutenticacion(usuario)
    }

    private fun respuestaAutenticacion(usuario: Usuario): AuthResponse = AuthResponse(
        token = jwtService.generar(usuario),
        expiraEn = jwtService.expirationMs,
        usuario = usuario.aUsuarioResponse()
    )
}
