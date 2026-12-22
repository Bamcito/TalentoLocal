package com.talentolocal.controller

import com.talentolocal.common.PageResponse
import com.talentolocal.dto.ActualizarEstadoRequest
import com.talentolocal.dto.PublicacionDetalleResponse
import com.talentolocal.dto.PublicacionResumenResponse
import com.talentolocal.dto.UsuarioResponse
import com.talentolocal.security.UserPrincipal
import com.talentolocal.service.PostService
import com.talentolocal.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMINISTRADOR')")
@Tag(name = "Administración", description = "Moderación básica. Requiere rol ADMINISTRADOR")
class AdminController(
    private val userService: UserService,
    private val postService: PostService
) {

    @GetMapping("/users")
    @Operation(summary = "Consultar usuarios")
    fun usuarios(
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "20") tamano: Int
    ): PageResponse<UsuarioResponse> = PageResponse.from(
        userService.listarParaAdministracion(
            PageRequest.of(
                pagina.coerceAtLeast(0),
                tamano.coerceIn(1, 50),
                Sort.by(Sort.Direction.DESC, "createdAt")
            )
        )
    )

    @PatchMapping("/users/{id}/activo")
    @Operation(summary = "Activar o desactivar una cuenta")
    fun cambiarActivo(
        @PathVariable id: Long,
        @RequestParam activo: Boolean,
        @AuthenticationPrincipal principal: UserPrincipal
    ): UsuarioResponse = userService.cambiarActivo(id, activo, principal.id)

    @GetMapping("/posts")
    @Operation(summary = "Consultar todas las publicaciones, incluidos estados de moderación")
    fun publicaciones(
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "20") tamano: Int
    ): PageResponse<PublicacionResumenResponse> = postService.listarParaAdministracion(pagina, tamano)

    @PatchMapping("/posts/{id}/estado")
    @Operation(summary = "Cambiar el estado de una publicación")
    fun cambiarEstado(
        @PathVariable id: Long,
        @Valid @RequestBody request: ActualizarEstadoRequest
    ): PublicacionDetalleResponse = postService.cambiarEstadoAdministracion(id, request.estado)
}
