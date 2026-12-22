package com.talentolocal.common

import org.springframework.data.domain.Page
import java.time.Instant

data class ErrorResponse(
    val fecha: Instant,
    val estado: Int,
    val error: String,
    val mensaje: String,
    val ruta: String,
    val erroresCampo: Map<String, String>? = null
)

data class PageResponse<T>(
    val contenido: List<T>,
    val pagina: Int,
    val tamano: Int,
    val totalElementos: Long,
    val totalPaginas: Int,
    val ultima: Boolean
) {
    companion object {
        fun <T> from(page: Page<T>): PageResponse<T> = PageResponse(
            contenido = page.content,
            pagina = page.number,
            tamano = page.size,
            totalElementos = page.totalElements,
            totalPaginas = page.totalPages,
            ultima = page.isLast
        )
    }
}
