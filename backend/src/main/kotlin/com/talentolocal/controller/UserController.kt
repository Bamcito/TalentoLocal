package com.talentolocal.controller

import com.talentolocal.common.PageResponse
import com.talentolocal.dto.ActualizarPerfilRequest
import com.talentolocal.dto.PerfilPublicoResponse
import com.talentolocal.dto.PublicacionResumenResponse
import com.talentolocal.dto.UsuarioResponse
import com.talentolocal.security.UserPrincipal
import com.talentolocal.service.PostService
import com.talentolocal.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Usuarios", description = "Perfil propio, perfiles públicos y publicaciones guardadas")
class UserController(
    private val userService: UserService,
    private val postService: PostService
) {

    @GetMapping("/me")
    @Operation(summary = "Obtener mi perfil")
    fun miPerfil(@AuthenticationPrincipal principal: UserPrincipal): UsuarioResponse =
        userService.obtenerPropio(principal.id)

    @PutMapping("/me")
    @Operation(summary = "Actualizar mi perfil")
    fun actualizarMiPerfil(
        @AuthenticationPrincipal principal: UserPrincipal,
        @Valid @RequestBody request: ActualizarPerfilRequest
    ): UsuarioResponse = userService.actualizar(principal.id, request)

    @GetMapping("/me/posts")
    @Operation(summary = "Listar mis publicaciones")
    fun misPublicaciones(
        @AuthenticationPrincipal principal: UserPrincipal,
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "10") tamano: Int
    ): PageResponse<PublicacionResumenResponse> =
        postService.listarPorUsuario(principal.id, pagina, tamano, principal.id)

    @GetMapping("/me/saved")
    @Operation(summary = "Listar mis publicaciones guardadas")
    fun guardadas(
        @AuthenticationPrincipal principal: UserPrincipal,
        @RequestParam(defaultValue = "0") pagina: Int,
        @RequestParam(defaultValue = "10") tamano: Int
    ): PageResponse<PublicacionResumenResponse> =
        postService.listarGuardadas(principal.id, pagina, tamano)

    @GetMapping("/{id}")
    @Operation(summary = "Obtener el perfil público de un usuario")
    fun perfilPublico(@PathVariable id: Long): PerfilPublicoResponse =
        userService.obtenerPublico(id)
}
