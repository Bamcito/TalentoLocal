package com.talentolocal.service

import com.talentolocal.common.BadRequestException
import com.talentolocal.common.ForbiddenException
import com.talentolocal.common.NotFoundException
import com.talentolocal.common.PageResponse
import com.talentolocal.domain.EstadoPublicacion
import com.talentolocal.domain.Etiqueta
import com.talentolocal.domain.MeGusta
import com.talentolocal.domain.Publicacion
import com.talentolocal.domain.PublicacionGuardada
import com.talentolocal.domain.TipoContenido
import com.talentolocal.dto.CrearPublicacionRequest
import com.talentolocal.dto.InteraccionResponse
import com.talentolocal.dto.PublicacionDetalleResponse
import com.talentolocal.dto.PublicacionResumenResponse
import com.talentolocal.repository.CategoriaRepository
import com.talentolocal.repository.ComentarioRepository
import com.talentolocal.repository.EtiquetaRepository
import com.talentolocal.repository.MeGustaRepository
import com.talentolocal.repository.PublicacionGuardadaRepository
import com.talentolocal.repository.PublicacionRepository
import com.talentolocal.repository.PublicacionSpecifications
import com.talentolocal.repository.UsuarioRepository
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class PostService(
    private val publicacionRepository: PublicacionRepository,
    private val usuarioRepository: UsuarioRepository,
    private val categoriaRepository: CategoriaRepository,
    private val etiquetaRepository: EtiquetaRepository,
    private val meGustaRepository: MeGustaRepository,
    private val guardadaRepository: PublicacionGuardadaRepository,
    private val comentarioRepository: ComentarioRepository
) {

    @Transactional(readOnly = true)
    fun listar(
        texto: String?,
        categoriaId: Long?,
        tipoContenido: TipoContenido?,
        pagina: Int,
        tamano: Int,
        usuarioActualId: Long?
    ): PageResponse<PublicacionResumenResponse> {
        val pageable = paginar(pagina, tamano)
        val page = publicacionRepository.findAll(
            PublicacionSpecifications.activas(texto, categoriaId, tipoContenido),
            pageable
        )
        return PageResponse.from(page.map { resumir(it, usuarioActualId) })
    }

    @Transactional(readOnly = true)
    fun listarPorUsuario(
        usuarioId: Long,
        pagina: Int,
        tamano: Int,
        usuarioActualId: Long?
    ): PageResponse<PublicacionResumenResponse> {
        usuarioRepository.findById(usuarioId).filter { it.activo }
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        val page = publicacionRepository.findByAutorIdAndEstadoOrderByCreatedAtDesc(
            usuarioId,
            EstadoPublicacion.ACTIVA,
            paginar(pagina, tamano)
        )
        return PageResponse.from(page.map { resumir(it, usuarioActualId) })
    }

    @Transactional(readOnly = true)
    fun listarGuardadas(
        usuarioId: Long,
        pagina: Int,
        tamano: Int
    ): PageResponse<PublicacionResumenResponse> {
        val page = publicacionRepository.findGuardadas(usuarioId, EstadoPublicacion.ACTIVA, paginar(pagina, tamano))
        return PageResponse.from(page.map { resumir(it, usuarioId) })
    }

    @Transactional(readOnly = true)
    fun obtener(id: Long, usuarioActualId: Long?): PublicacionDetalleResponse {
        val publicacion = buscarActiva(id)
        return detallar(publicacion, usuarioActualId)
    }

    @Transactional
    fun crear(usuarioId: Long, request: CrearPublicacionRequest): PublicacionDetalleResponse {
        val autor = usuarioRepository.findById(usuarioId).filter { it.activo }
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        val categoria = categoriaRepository.findById(requireNotNull(request.categoriaId))
            .orElseThrow { NotFoundException("Categoría no encontrada") }

        val publicacion = Publicacion(
            autor = autor,
            titulo = request.titulo.trim(),
            descripcion = request.descripcion.trim(),
            contenido = request.contenido.trim(),
            tipoContenido = requireNotNull(request.tipoContenido),
            categoria = categoria,
            imagenUrl = limpiar(request.imagenUrl),
            enlaceExterno = limpiar(request.enlaceExterno),
            etiquetas = resolverEtiquetas(request.etiquetas)
        )
        val guardada = publicacionRepository.save(publicacion)
        return detallar(guardada, usuarioId)
    }

    @Transactional
    fun actualizar(id: Long, usuarioId: Long, request: CrearPublicacionRequest): PublicacionDetalleResponse {
        val publicacion = buscarActiva(id)
        verificarAutor(publicacion, usuarioId)

        val categoria = categoriaRepository.findById(requireNotNull(request.categoriaId))
            .orElseThrow { NotFoundException("Categoría no encontrada") }

        publicacion.titulo = request.titulo.trim()
        publicacion.descripcion = request.descripcion.trim()
        publicacion.contenido = request.contenido.trim()
        publicacion.tipoContenido = requireNotNull(request.tipoContenido)
        publicacion.categoria = categoria
        publicacion.imagenUrl = limpiar(request.imagenUrl)
        publicacion.enlaceExterno = limpiar(request.enlaceExterno)
        publicacion.etiquetas.clear()
        publicacion.etiquetas.addAll(resolverEtiquetas(request.etiquetas))

        val guardada = publicacionRepository.save(publicacion)
        return detallar(guardada, usuarioId)
    }

    @Transactional
    fun eliminar(id: Long, usuarioId: Long) {
        val publicacion = buscarActiva(id)
        verificarAutor(publicacion, usuarioId)
        publicacion.estado = EstadoPublicacion.ELIMINADA
        publicacionRepository.save(publicacion)
    }

    @Transactional
    fun darMeGusta(id: Long, usuarioId: Long): InteraccionResponse {
        val publicacion = buscarActiva(id)
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        if (!meGustaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioId)) {
            meGustaRepository.save(MeGusta(publicacion = publicacion, usuario = usuario))
        }
        return InteraccionResponse(
            activo = true,
            cantidad = meGustaRepository.countByPublicacionId(id)
        )
    }

    @Transactional
    fun quitarMeGusta(id: Long, usuarioId: Long): InteraccionResponse {
        buscarActiva(id)
        meGustaRepository.deleteByPublicacionIdAndUsuarioId(id, usuarioId)
        return InteraccionResponse(
            activo = false,
            cantidad = meGustaRepository.countByPublicacionId(id)
        )
    }

    @Transactional
    fun guardar(id: Long, usuarioId: Long): InteraccionResponse {
        val publicacion = buscarActiva(id)
        val usuario = usuarioRepository.findById(usuarioId)
            .orElseThrow { NotFoundException("Usuario no encontrado") }
        if (!guardadaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioId)) {
            guardadaRepository.save(PublicacionGuardada(publicacion = publicacion, usuario = usuario))
        }
        return InteraccionResponse(activo = true, cantidad = 1)
    }

    @Transactional
    fun quitarGuardada(id: Long, usuarioId: Long): InteraccionResponse {
        buscarActiva(id)
        guardadaRepository.deleteByPublicacionIdAndUsuarioId(id, usuarioId)
        return InteraccionResponse(activo = false, cantidad = 0)
    }

    @Transactional
    fun cambiarEstadoAdministracion(id: Long, estadoTexto: String): PublicacionDetalleResponse {
        val estado = try {
            EstadoPublicacion.valueOf(estadoTexto.trim().uppercase())
        } catch (_: IllegalArgumentException) {
            throw BadRequestException("Estado no válido. Use ACTIVA, INACTIVA o ELIMINADA")
        }
        val publicacion = publicacionRepository.findById(id)
            .orElseThrow { NotFoundException("Publicación no encontrada") }
        publicacion.estado = estado
        return detallar(publicacionRepository.save(publicacion), null)
    }

    @Transactional(readOnly = true)
    fun listarParaAdministracion(pagina: Int, tamano: Int): PageResponse<PublicacionResumenResponse> {
        val page = publicacionRepository.findAll(paginar(pagina, tamano))
        return PageResponse.from(page.map { resumir(it, null) })
    }

    private fun buscarActiva(id: Long): Publicacion =
        publicacionRepository.findByEstadoAndId(EstadoPublicacion.ACTIVA, id)
            ?: throw NotFoundException("Publicación no encontrada")

    private fun verificarAutor(publicacion: Publicacion, usuarioId: Long) {
        if (publicacion.autor.id != usuarioId) {
            throw ForbiddenException("Solo el autor puede modificar esta publicación")
        }
    }

    private fun resumir(publicacion: Publicacion, usuarioActualId: Long?): PublicacionResumenResponse {
        val id = requireNotNull(publicacion.id)
        return publicacion.aResumen(
            cantidadMeGusta = meGustaRepository.countByPublicacionId(id),
            cantidadComentarios = comentarioRepository.countByPublicacionId(id),
            meGusta = usuarioActualId != null && meGustaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioActualId),
            guardado = usuarioActualId != null && guardadaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioActualId)
        )
    }

    private fun detallar(publicacion: Publicacion, usuarioActualId: Long?): PublicacionDetalleResponse {
        val id = requireNotNull(publicacion.id)
        return publicacion.aDetalle(
            cantidadMeGusta = meGustaRepository.countByPublicacionId(id),
            cantidadComentarios = comentarioRepository.countByPublicacionId(id),
            meGusta = usuarioActualId != null && meGustaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioActualId),
            guardado = usuarioActualId != null && guardadaRepository.existsByPublicacionIdAndUsuarioId(id, usuarioActualId)
        )
    }

    private fun resolverEtiquetas(nombres: List<String>): MutableSet<Etiqueta> {
        val normalizados = nombres.asSequence()
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }
            .distinct()
            .take(8)
            .toList()

        return normalizados.mapTo(mutableSetOf()) { nombre ->
            etiquetaRepository.findByNombreIgnoreCase(nombre)
                .orElseGet { etiquetaRepository.save(Etiqueta(nombre = nombre)) }
        }
    }

    private fun paginar(pagina: Int, tamano: Int): Pageable = PageRequest.of(
        pagina.coerceAtLeast(0),
        tamano.coerceIn(1, 50),
        Sort.by(Sort.Direction.DESC, "createdAt")
    )

    private fun limpiar(valor: String?): String? = valor?.trim()?.takeIf { it.isNotEmpty() }
}
