package com.talentolocal.repository

import com.talentolocal.domain.Categoria
import com.talentolocal.domain.Comentario
import com.talentolocal.domain.EstadoPublicacion
import com.talentolocal.domain.Etiqueta
import com.talentolocal.domain.MeGusta
import com.talentolocal.domain.Publicacion
import com.talentolocal.domain.PublicacionGuardada
import com.talentolocal.domain.Usuario
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.JpaSpecificationExecutor
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.Optional

interface UsuarioRepository : JpaRepository<Usuario, Long> {
    fun findByCorreoIgnoreCase(correo: String): Optional<Usuario>
    fun existsByCorreoIgnoreCase(correo: String): Boolean
}

interface CategoriaRepository : JpaRepository<Categoria, Long> {
    fun findAllByOrderByNombreAsc(): List<Categoria>
}

interface EtiquetaRepository : JpaRepository<Etiqueta, Long> {
    fun findByNombreIgnoreCase(nombre: String): Optional<Etiqueta>
    fun findAllByOrderByNombreAsc(): List<Etiqueta>
}

interface PublicacionRepository : JpaRepository<Publicacion, Long>, JpaSpecificationExecutor<Publicacion> {
    @EntityGraph(attributePaths = ["autor", "categoria", "etiquetas"])
    fun findByEstadoAndId(estado: EstadoPublicacion, id: Long): Publicacion?

    @EntityGraph(attributePaths = ["autor", "categoria", "etiquetas"])
    fun findByAutorIdAndEstadoOrderByCreatedAtDesc(
        usuarioId: Long,
        estado: EstadoPublicacion,
        pageable: Pageable
    ): Page<Publicacion>

    @EntityGraph(attributePaths = ["autor", "categoria", "etiquetas"])
    @Query(
        value = """
            SELECT g.publicacion FROM PublicacionGuardada g
            WHERE g.usuario.id = :usuarioId AND g.publicacion.estado = :estado
            ORDER BY g.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(g) FROM PublicacionGuardada g
            WHERE g.usuario.id = :usuarioId AND g.publicacion.estado = :estado
        """
    )
    fun findGuardadas(
        @Param("usuarioId") usuarioId: Long,
        @Param("estado") estado: EstadoPublicacion,
        pageable: Pageable
    ): Page<Publicacion>
}

interface ComentarioRepository : JpaRepository<Comentario, Long> {
    @EntityGraph(attributePaths = ["autor"])
    fun findByPublicacionIdOrderByCreatedAtAsc(publicacionId: Long, pageable: Pageable): Page<Comentario>

    fun countByPublicacionId(publicacionId: Long): Long

    fun findByIdAndPublicacionId(id: Long, publicacionId: Long): Comentario?
}

interface MeGustaRepository : JpaRepository<MeGusta, Long> {
    fun existsByPublicacionIdAndUsuarioId(publicacionId: Long, usuarioId: Long): Boolean
    fun countByPublicacionId(publicacionId: Long): Long
    fun deleteByPublicacionIdAndUsuarioId(publicacionId: Long, usuarioId: Long): Long
}

interface PublicacionGuardadaRepository : JpaRepository<PublicacionGuardada, Long> {
    fun existsByPublicacionIdAndUsuarioId(publicacionId: Long, usuarioId: Long): Boolean
    fun deleteByPublicacionIdAndUsuarioId(publicacionId: Long, usuarioId: Long): Long
}
