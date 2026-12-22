package com.talentolocal.service

import com.talentolocal.domain.Categoria
import com.talentolocal.domain.Etiqueta
import com.talentolocal.domain.Publicacion
import com.talentolocal.domain.Usuario
import com.talentolocal.dto.CategoriaResponse
import com.talentolocal.dto.EtiquetaResponse
import com.talentolocal.dto.PerfilPublicoResponse
import com.talentolocal.dto.PublicacionDetalleResponse
import com.talentolocal.dto.PublicacionResumenResponse
import com.talentolocal.dto.UsuarioResponse

fun Usuario.aPerfilPublico(): PerfilPublicoResponse = PerfilPublicoResponse(
    id = requireNotNull(id),
    nombre = nombre,
    fotoUrl = fotoUrl,
    biografia = biografia,
    institucion = institucion,
    carrera = carrera,
    ciudad = ciudad,
    fechaRegistro = createdAt
)

fun Usuario.aUsuarioResponse(): UsuarioResponse = UsuarioResponse(
    id = requireNotNull(id),
    nombre = nombre,
    correo = correo,
    fotoUrl = fotoUrl,
    biografia = biografia,
    institucion = institucion,
    carrera = carrera,
    ciudad = ciudad,
    rol = rol,
    activo = activo,
    fechaRegistro = createdAt
)

fun Categoria.aResponse(): CategoriaResponse = CategoriaResponse(
    id = requireNotNull(id),
    nombre = nombre,
    descripcion = descripcion
)

fun Etiqueta.aResponse(): EtiquetaResponse = EtiquetaResponse(
    id = requireNotNull(id),
    nombre = nombre
)

fun Publicacion.aResumen(
    cantidadMeGusta: Long,
    cantidadComentarios: Long,
    meGusta: Boolean,
    guardado: Boolean
): PublicacionResumenResponse = PublicacionResumenResponse(
    id = requireNotNull(id),
    autor = autor.aPerfilPublico(),
    titulo = titulo,
    descripcion = descripcion,
    tipoContenido = tipoContenido,
    categoria = categoria.aResponse(),
    imagenUrl = imagenUrl,
    enlaceExterno = enlaceExterno,
    etiquetas = etiquetas.sortedBy { it.nombre }.map { it.aResponse() },
    fechaPublicacion = createdAt,
    fechaActualizacion = updatedAt,
    cantidadMeGusta = cantidadMeGusta,
    cantidadComentarios = cantidadComentarios,
    meGusta = meGusta,
    guardado = guardado
)

fun Publicacion.aDetalle(
    cantidadMeGusta: Long,
    cantidadComentarios: Long,
    meGusta: Boolean,
    guardado: Boolean
): PublicacionDetalleResponse = PublicacionDetalleResponse(
    id = requireNotNull(id),
    autor = autor.aPerfilPublico(),
    titulo = titulo,
    descripcion = descripcion,
    contenido = contenido,
    tipoContenido = tipoContenido,
    categoria = categoria.aResponse(),
    imagenUrl = imagenUrl,
    enlaceExterno = enlaceExterno,
    etiquetas = etiquetas.sortedBy { it.nombre }.map { it.aResponse() },
    estado = estado.name,
    fechaPublicacion = createdAt,
    fechaActualizacion = updatedAt,
    cantidadMeGusta = cantidadMeGusta,
    cantidadComentarios = cantidadComentarios,
    meGusta = meGusta,
    guardado = guardado
)
