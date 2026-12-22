package com.talentolocal.controller

import com.talentolocal.dto.CategoriaResponse
import com.talentolocal.dto.EtiquetaResponse
import com.talentolocal.service.CatalogService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Catálogos", description = "Categorías y etiquetas disponibles")
class CatalogController(
    private val catalogService: CatalogService
) {

    @GetMapping("/categories")
    @Operation(summary = "Listar categorías")
    fun categorias(): List<CategoriaResponse> = catalogService.categorias()

    @GetMapping("/tags")
    @Operation(summary = "Listar etiquetas")
    fun etiquetas(): List<EtiquetaResponse> = catalogService.etiquetas()
}
