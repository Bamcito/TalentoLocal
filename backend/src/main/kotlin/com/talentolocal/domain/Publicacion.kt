package com.talentolocal.domain

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.JoinTable
import jakarta.persistence.ManyToMany
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import org.hibernate.annotations.CreationTimestamp
import org.hibernate.annotations.UpdateTimestamp
import java.time.Instant

@Entity
@Table(name = "publicaciones")
class Publicacion(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    var autor: Usuario = Usuario(),

    @Column(nullable = false, length = 200)
    var titulo: String = "",

    @Column(nullable = false, length = 500)
    var descripcion: String = "",

    @Column(nullable = false, columnDefinition = "TEXT")
    var contenido: String = "",

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_contenido", nullable = false, length = 30)
    var tipoContenido: TipoContenido = TipoContenido.OTRO,

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categoria_id", nullable = false)
    var categoria: Categoria = Categoria(),

    @Column(name = "imagen_url", length = 500)
    var imagenUrl: String? = null,

    @Column(name = "enlace_externo", length = 500)
    var enlaceExterno: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    var estado: EstadoPublicacion = EstadoPublicacion.ACTIVA,

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "publicacion_etiquetas",
        joinColumns = [JoinColumn(name = "publicacion_id")],
        inverseJoinColumns = [JoinColumn(name = "etiqueta_id")]
    )
    var etiquetas: MutableSet<Etiqueta> = mutableSetOf(),

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    var createdAt: Instant = Instant.now(),

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now()
)
