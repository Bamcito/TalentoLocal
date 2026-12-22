package com.talentolocal.controller

import com.talentolocal.common.PageResponse
import com.talentolocal.dto.ComentarioResponse
import com.talentolocal.dto.CrearComentarioRequest
import com.talentolocal.security.UserPrincipal
import com.talentolocal.service.CommentService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Comentarios", description = "Comentarios de publicaciones")
class CommentController(
    private val commentService: CommentService
) {

    @GetMapping("/posts/{postId}/comments")
    @Operation(summary = "Listar comentarios de una publicación")
    fun listar(
        @PathVariable postId: Long,
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "50") tamano: Int,
        @AuthenticationPrincipal principal: UserPrincipal?
    ): PageResponse<ComentarioResponse> =
        commentService.listar(postId, pagina, tamano, principal)

    @PostMapping("/posts/{postId}/comments")
    @Operation(summary = "Comentar una publicación")
    fun crear(
        @PathVariable postId: Long,
        @AuthenticationPrincipal principal: UserPrincipal,
        @Valid @RequestBody request: CrearComentarioRequest
    ): ResponseEntity<ComentarioResponse> = ResponseEntity
        .status(HttpStatus.CREATED)
        .body(commentService.crear(postId, principal.id, request))

    @DeleteMapping("/comments/{commentId}")
    @Operation(summary = "Eliminar un comentario propio", description = "El autor de la publicación y un administrador también pueden eliminarlo.")
    fun eliminar(
        @PathVariable commentId: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): ResponseEntity<Void> {
        commentService.eliminar(commentId, principal)
        return ResponseEntity.noContent().build()
    }
}
