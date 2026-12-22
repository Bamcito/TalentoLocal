package com.talentolocal.service

import com.talentolocal.common.ConflictException
import com.talentolocal.common.NotFoundException
import com.talentolocal.domain.Usuario
import com.talentolocal.dto.ActualizarPerfilRequest
import com.talentolocal.dto.PerfilPublicoResponse
import com.talentolocal.dto.UsuarioResponse
import com.talentolocal.repository.UsuarioRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val usuarioRepository: UsuarioRepository
) {

    @Transactional(readOnly = true)
    fun obtenerPropio(usuarioId: Long): UsuarioResponse = buscarActivo(usuarioId).aUsuarioResponse()

    @Transactional(readOnly = true)
    fun obtenerPublico(usuarioId: Long): PerfilPublicoResponse = buscarActivo(usuarioId).aPerfilPublico()

    @Transactional
    fun actualizar(usuarioId: Long, request: ActualizarPerfilRequest): UsuarioResponse {
        val usuario = buscarActivo(usuarioId)
        val nuevoCorreo = request.correo.trim().lowercase()
        if (nuevoCorreo != usuario.correo && usuarioRepository.existsByCorreoIgnoreCase(nuevoCorreo)) {
            throw ConflictException("El correo ya está asociado a otra cuenta")
        }

        usuario.nombre = request.nombre.trim()
        usuario.correo = nuevoCorreo
        usuario.biografia = limpiar(request.biografia)
        usuario.fotoUrl = limpiar(request.fotoUrl)
        usuario.institucion = limpiar(request.institucion)
        usuario.carrera = limpiar(request.carrera)
        usuario.ciudad = limpiar(request.ciudad)
        return usuarioRepository.save(usuario).aUsuarioResponse()
    }

    @Transactional(readOnly = true)
    fun listarParaAdministracion(pageable: Pageable): Page<UsuarioResponse> =
        usuarioRepository.findAll(pageable).map { it.aUsuarioResponse() }

    @Transactional
    fun cambiarActivo(usuarioId: Long, activo: Boolean, administradorId: Long): UsuarioResponse {
        if (usuarioId == administradorId && !activo) {
            throw ConflictException("No puede desactivar su propia cuenta de administrador")
        }
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        usuario.activo = activo
        return usuarioRepository.save(usuario).aUsuarioResponse()
    }

    @Transactional(readOnly = true)
    fun buscarActivo(usuarioId: Long): Usuario =
        usuarioRepository.findById(usuarioId)
            .filter { it.activo }
            .orElseThrow { NotFoundException("Usuario no encontrado") }

    private fun limpiar(valor: String?): String? = valor?.trim()?.takeIf { it.isNotEmpty() }
}
