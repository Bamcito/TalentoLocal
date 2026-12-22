package com.talentolocal.security

import com.talentolocal.repository.UsuarioRepository
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val jwtService: JwtService,
    private val usuarioRepository: UsuarioRepository
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain
    ) {
        val encabezado = request.getHeader(HttpHeaders.AUTHORIZATION)
        if (encabezado?.startsWith("Bearer ", ignoreCase = true) == true &&
            SecurityContextHolder.getContext().authentication == null
        ) {
            val token = encabezado.substring(7).trim()
            val usuarioId = jwtService.extraerUsuarioId(token)
            if (usuarioId != null) {
                usuarioRepository.findById(usuarioId)
                    .filter { it.activo }
                    .ifPresent { usuario ->
                        val principal = UserPrincipal(
                            id = requireNotNull(usuario.id),
                            correo = usuario.correo,
                            rol = usuario.rol
                        )
                        val autenticacion = UsernamePasswordAuthenticationToken(
                            principal,
                            null,
                            listOf(SimpleGrantedAuthority("ROLE_${usuario.rol.name}"))
                        )
                        autenticacion.details = WebAuthenticationDetailsSource().buildDetails(request)
                        SecurityContextHolder.getContext().authentication = autenticacion
                    }
            }
        }
        filterChain.doFilter(request, response)
    }
}
