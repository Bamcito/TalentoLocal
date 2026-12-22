package com.talentolocal.repository

import com.talentolocal.domain.EstadoPublicacion
import com.talentolocal.domain.Publicacion
import com.talentolocal.domain.TipoContenido
import org.springframework.data.jpa.domain.Specification
import jakarta.persistence.criteria.Predicate

object PublicacionSpecifications {

    fun activas(
        texto: String?,
        categoriaId: Long?,
        tipoContenido: TipoContenido?
    ): Specification<Publicacion> = Specification { root, _, cb ->
        val predicados = mutableListOf<Predicate>(
            cb.equal(root.get<EstadoPublicacion>("estado"), EstadoPublicacion.ACTIVA)
        )

        if (!texto.isNullOrBlank()) {
            val patron = "%${texto.trim().lowercase()}%"
            predicados += cb.or(
                cb.like(cb.lower(root.get("titulo")), patron),
                cb.like(cb.lower(root.get("descripcion")), patron),
                cb.like(cb.lower(root.get("contenido")), patron)
            )
        }
        if (categoriaId != null) {
            predicados += cb.equal(root.get<Any>("categoria").get<Long>("id"), categoriaId)
        }
        if (tipoContenido != null) {
            predicados += cb.equal(root.get<TipoContenido>("tipoContenido"), tipoContenido)
        }

        cb.and(*predicados.toTypedArray())
    }
}
