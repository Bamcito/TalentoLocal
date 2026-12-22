package com.talentolocal.service

import com.talentolocal.common.ForbiddenException
import com.talentolocal.common.NotFoundException
import com.talentolocal.common.PageResponse
import com.talentolocal.domain.Comentario
import com.talentolocal.domain.EstadoPublicacion
import com.talentolocal.domain.Rol
import com.talentolocal.dto.ComentarioResponse
import com.talentolocal.dto.CrearComentarioRequest
import com.talentolocal.repository.ComentarioRepository
import com.talentolocal.repository.PublicacionRepository
import com.talentolocal.repository.UsuarioRepository
import com.talentolocal.security.UserPrincipal
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CommentService(
    private val comentarioRepository: ComentarioRepository,
    private val publicacionRepository: PublicacionRepository,
    private val usuarioRepository: UsuarioRepository
) {

    @Transactional(readOnly = true)
    fun listar(publicacionId: Long, pagina: Int, tamano: Int, principal: UserPrincipal?): PageResponse<ComentarioResponse> {
        val publicacion = publicacionRepository.findByEstadoAndId(EstadoPublicacion.ACTIVA, publicacionId)
            ?: throw NotFoundException("Publicación no encontrada")
        val page = comentarioRepository.findByPublicacionIdOrderByCreatedAtAsc(
            publicacionId,
            PageRequest.of(pagina.coerceAtLeast(0), tamano.coerceIn(1, 100), Sort.by("createdAt"))
        )
        return PageResponse.from(page.map { mapear(it, publicacion.autor.id, principal) })
    }

    @Transactional
    fun crear(publicacionId: Long, usuarioId: Long, request: CrearComentarioRequest): ComentarioResponse {
        val publicacion = publicacionRepository.findByEstadoAndId(EstadoPublicacion.ACTIVA, publicacionId)
            ?: throw NotFoundException("Publicación no encontrada")
        val autor = usuarioRepository.findById(usuarioId).filter { it.activo }
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        val comentario = comentarioRepository.save(
            Comentario(
                publicacion = publicacion,
                autor = autor,
                contenido = request.contenido.trim()
            )
        )
        return mapear(
            comentario,
            publicacion.autor.id,
            UserPrincipal(usuarioId, autor.correo, autor.rol)
        )
    }

    @Transactional
    fun eliminar(comentarioId: Long, principal: UserPrincipal) {
        val comentario = comentarioRepository.findById(comentarioId)
            .orElseThrow { NotFoundException("Comentario no encontrado") }
        val esAutorComentario = comentario.autor.id == principal.id
        val esAutorPublicacion = comentario.publicacion.autor.id == principal.id
        val esAdministrador = principal.rol == Rol.ADMINISTRADOR
        if (!esAutorComentario && !esAutorPublicacion && !esAdministrador) {
            throw ForbiddenException("No puede eliminar este comentario")
        }
        comentarioRepository.delete(comentario)
    }

    private fun mapear(comentario: Comentario, autorPublicacionId: Long?, principal: UserPrincipal?): ComentarioResponse {
        val esPropio = principal?.id == comentario.autor.id
        val puedeEliminar = principal != null && (
            esPropio ||
                principal.id == autorPublicacionId ||
                principal.rol == Rol.ADMINISTRADOR
            )
        return ComentarioResponse(
            id = requireNotNull(comentario.id),
            contenido = comentario.contenido,
            autor = comentario.autor.aPerfilPublico(),
            fechaCreacion = comentario.createdAt,
            esPropio = esPropio,
            puedeEliminar = puedeEliminar
        )
    }
}
