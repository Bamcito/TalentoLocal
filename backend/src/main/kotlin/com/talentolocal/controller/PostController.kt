package com.talentolocal.controller

import com.talentolocal.common.PageResponse
import com.talentolocal.domain.TipoContenido
import com.talentolocal.dto.CrearPublicacionRequest
import com.talentolocal.dto.InteraccionResponse
import com.talentolocal.dto.PublicacionDetalleResponse
import com.talentolocal.dto.PublicacionResumenResponse
import com.talentolocal.security.UserPrincipal
import com.talentolocal.service.PostService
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
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/posts")
@Tag(name = "Publicaciones", description = "Feed, búsqueda, CRUD y publicaciones por usuario")
class PostController(
    private val postService: PostService
) {

    @GetMapping
    @Operation(summary = "Feed paginado", description = "Ordenado por fecha de creación descendente. Permite buscar y filtrar.")
    fun feed(
        @RequestParam(required = false) q: String?,
        @RequestParam(required = false) categoriaId: Long?,
        @RequestParam(required = false) tipo: TipoContenido?,
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "10") tamano: Int,
        @AuthenticationPrincipal principal: UserPrincipal?
    ): PageResponse<PublicacionResumenResponse> =
        postService.listar(q, categoriaId, tipo, pagina, tamano, principal?.id)

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el detalle de una publicación")
    fun detalle(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal?
    ): PublicacionDetalleResponse = postService.obtener(id, principal?.id)

    @GetMapping("/user/{userId}")
    @Operation(summary = "Listar publicaciones de un usuario")
    fun porUsuario(
        @PathVariable userId: Long,
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "10") tamano: Int,
        @AuthenticationPrincipal principal: UserPrincipal?
    ): PageResponse<PublicacionResumenResponse> =
        postService.listarPorUsuario(userId, pagina, tamano, principal?.id)

    @PostMapping
    @Operation(summary = "Crear una publicación educativa")
    fun crear(
        @AuthenticationPrincipal principal: UserPrincipal,
        @Valid @RequestBody request: CrearPublicacionRequest
    ): ResponseEntity<PublicacionDetalleResponse> = ResponseEntity
        .status(HttpStatus.CREATED)
        .body(postService.crear(principal.id, request))

    @PutMapping("/{id}")
    @Operation(summary = "Editar una publicación propia")
    fun actualizar(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal,
        @Valid @RequestBody request: CrearPublicacionRequest
    ): PublicacionDetalleResponse = postService.actualizar(id, principal.id, request)

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar una publicación propia", description = "Aplica borrado lógico con estado ELIMINADA.")
    fun eliminar(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): ResponseEntity<Void> {
        postService.eliminar(id, principal.id)
        return ResponseEntity.noContent().build()
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "Dar me gusta", description = "Operación idempotente: no genera duplicados.")
    fun darMeGusta(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): InteraccionResponse = postService.darMeGusta(id, principal.id)

    @DeleteMapping("/{id}/like")
    @Operation(summary = "Quitar me gusta")
    fun quitarMeGusta(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): InteraccionResponse = postService.quitarMeGusta(id, principal.id)

    @PostMapping("/{id}/save")
    @Operation(summary = "Guardar publicación", description = "Operación idempotente: no genera duplicados.")
    fun guardar(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): InteraccionResponse = postService.guardar(id, principal.id)

    @DeleteMapping("/{id}/save")
    @Operation(summary = "Quitar publicación de guardados")
    fun quitarGuardada(
        @PathVariable id: Long,
        @AuthenticationPrincipal principal: UserPrincipal
    ): InteraccionResponse = postService.quitarGuardada(id, principal.id)
}
