package com.talentolocal.app.features.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.Categoria
import com.talentolocal.app.core.network.CrearPublicacionRequest
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.CatalogRepository
import com.talentolocal.app.data.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EditorUiState(
    val titulo: String = "",
    val descripcion: String = "",
    val contenido: String = "",
    val tipoContenido: String = "TUTORIAL",
    val categoriaId: Long? = null,
    val etiquetas: String = "",
    val imagenUrl: String = "",
    val enlaceExterno: String = "",
    val categorias: List<Categoria> = emptyList(),
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
    val publicacionGuardadaId: Long? = null
)

class EditorViewModel(
    private val postRepository: PostRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(EditorUiState())
    val estado: StateFlow<EditorUiState> = _estado.asStateFlow()

    fun cargar(postId: Long?) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val categorias = catalogRepository.categorias()
                if (postId != null) {
                    val publicacion = postRepository.detalle(postId)
                    _estado.value = _estado.value.copy(
                        titulo = publicacion.titulo,
                        descripcion = publicacion.descripcion,
                        contenido = publicacion.contenido,
                        tipoContenido = publicacion.tipoContenido,
                        categoriaId = publicacion.categoria.id,
                        etiquetas = publicacion.etiquetas.joinToString(", ") { it.nombre },
                        imagenUrl = publicacion.imagenUrl.orEmpty(),
                        enlaceExterno = publicacion.enlaceExterno.orEmpty(),
                        categorias = categorias,
                        cargando = false
                    )
                } else {
                    _estado.value = _estado.value.copy(categorias = categorias, cargando = false)
                }
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudo preparar el formulario"
                )
            }
        }
    }

    fun cambiarTitulo(valor: String) = actualizar { copy(titulo = valor, error = null) }
    fun cambiarDescripcion(valor: String) = actualizar { copy(descripcion = valor, error = null) }
    fun cambiarContenido(valor: String) = actualizar { copy(contenido = valor, error = null) }
    fun cambiarTipo(valor: String) = actualizar { copy(tipoContenido = valor, error = null) }
    fun cambiarCategoria(id: Long) = actualizar { copy(categoriaId = id, error = null) }
    fun cambiarEtiquetas(valor: String) = actualizar { copy(etiquetas = valor, error = null) }
    fun cambiarImagenUrl(valor: String) = actualizar { copy(imagenUrl = valor, error = null) }
    fun cambiarEnlaceExterno(valor: String) = actualizar { copy(enlaceExterno = valor, error = null) }

    fun guardar(postId: Long?) {
        val estado = _estado.value
        val error = validar(estado)
        if (error != null) {
            _estado.value = estado.copy(error = error)
            return
        }
        if (estado.guardando) return

        val etiquetas = estado.etiquetas.split(",")
            .map { it.trim().removePrefix("#") }
            .filter { it.isNotBlank() }
            .distinct()
            .take(8)
        val request = CrearPublicacionRequest(
            titulo = estado.titulo.trim(),
            descripcion = estado.descripcion.trim(),
            contenido = estado.contenido.trim(),
            tipoContenido = estado.tipoContenido,
            categoriaId = requireNotNull(estado.categoriaId),
            imagenUrl = estado.imagenUrl.trim().takeIf { it.isNotBlank() },
            enlaceExterno = estado.enlaceExterno.trim().takeIf { it.isNotBlank() },
            etiquetas = etiquetas
        )

        viewModelScope.launch {
            _estado.value = estado.copy(guardando = true, error = null)
            try {
                val resultado = if (postId == null) {
                    postRepository.crear(request)
                } else {
                    postRepository.actualizar(postId, request)
                }
                _estado.value = _estado.value.copy(
                    guardando = false,
                    publicacionGuardadaId = resultado.id
                )
            } catch (e: ApiException) {
                val detalle = e.erroresCampo?.values?.firstOrNull()
                _estado.value = _estado.value.copy(
                    guardando = false,
                    error = detalle ?: e.message ?: "No se pudo guardar la publicación"
                )
            }
        }
    }

    fun consumirExito() {
        _estado.value = _estado.value.copy(publicacionGuardadaId = null)
    }

    private fun validar(estado: EditorUiState): String? = when {
        estado.titulo.trim().length < 5 -> "El título debe tener al menos 5 caracteres"
        estado.descripcion.trim().length < 10 -> "La descripción debe tener al menos 10 caracteres"
        estado.contenido.trim().length < 20 -> "El contenido debe tener al menos 20 caracteres"
        estado.categoriaId == null -> "Selecciona una categoría"
        estado.etiquetas.split(",").count { it.isNotBlank() } > 8 -> "Puedes usar máximo 8 etiquetas"
        else -> null
    }

    private fun actualizar(transformacion: EditorUiState.() -> EditorUiState) {
        _estado.value = _estado.value.transformacion()
    }

    companion object {
        fun fabrica(postRepository: PostRepository, catalogRepository: CatalogRepository) = fabricaViewModel {
            EditorViewModel(postRepository, catalogRepository)
        }
    }
}
