package com.talentolocal.service

import com.talentolocal.dto.CategoriaResponse
import com.talentolocal.dto.EtiquetaResponse
import com.talentolocal.repository.CategoriaRepository
import com.talentolocal.repository.EtiquetaRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CatalogService(
    private val categoriaRepository: CategoriaRepository,
    private val etiquetaRepository: EtiquetaRepository
) {
    @Transactional(readOnly = true)
    fun categorias(): List<CategoriaResponse> =
        categoriaRepository.findAllByOrderByNombreAsc().map { it.aResponse() }

    @Transactional(readOnly = true)
    fun etiquetas(): List<EtiquetaResponse> =
        etiquetaRepository.findAllByOrderByNombreAsc().map { it.aResponse() }
}
