package com.talentolocal.app.features.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.Comentario
import com.talentolocal.app.core.network.PublicacionDetalle
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.core.session.SessionManager
import com.talentolocal.app.data.AppEvents
import com.talentolocal.app.data.CommentRepository
import com.talentolocal.app.data.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PostDetailUiState(
    val publicacion: PublicacionDetalle? = null,
    val comentarios: List<Comentario> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val textoComentario: String = "",
    val enviandoComentario: Boolean = false,
    val errorComentario: String? = null,
    val eliminandoPublicacion: Boolean = false,
    val publicacionEliminada: Boolean = false
)

class PostDetailViewModel(
    private val postRepository: PostRepository,
    private val commentRepository: CommentRepository,
    val sessionManager: SessionManager,
    events: AppEvents
) : ViewModel() {

    private val _estado = MutableStateFlow(PostDetailUiState())
    val estado: StateFlow<PostDetailUiState> = _estado.asStateFlow()

    private var publicacionId: Long = 0

    init {
        viewModelScope.launch {
            events.publicacionesCambiaron.collect {
                if (publicacionId != 0L) cargar(publicacionId)
            }
        }
    }

    fun cargar(id: Long) {
        publicacionId = id
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val publicacion = postRepository.detalle(id)
                val comentarios = commentRepository.listar(id).contenido
                _estado.value = _estado.value.copy(
                    publicacion = publicacion,
                    comentarios = comentarios,
                    cargando = false
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudo cargar la publicación"
                )
            }
        }
    }

    fun alternarMeGusta() {
        val publicacion = _estado.value.publicacion ?: return
        _estado.value = _estado.value.copy(
            publicacion = publicacion.copy(
                meGusta = !publicacion.meGusta,
                cantidadMeGusta = (publicacion.cantidadMeGusta + if (publicacion.meGusta) -1 else 1).coerceAtLeast(0)
            )
        )
        viewModelScope.launch {
            try {
                val respuesta = if (publicacion.meGusta) {
                    postRepository.quitarMeGusta(publicacion.id)
                } else {
                    postRepository.darMeGusta(publicacion.id)
                }
                actualizarPublicacion {
                    it.copy(meGusta = respuesta.activo, cantidadMeGusta = respuesta.cantidad)
                }
            } catch (e: ApiException) {
                actualizarPublicacion { publicacion }
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun alternarGuardado() {
        val publicacion = _estado.value.publicacion ?: return
        _estado.value = _estado.value.copy(
            publicacion = publicacion.copy(guardado = !publicacion.guardado)
        )
        viewModelScope.launch {
            try {
                val respuesta = if (publicacion.guardado) {
                    postRepository.quitarGuardada(publicacion.id)
                } else {
                    postRepository.guardar(publicacion.id)
                }
                actualizarPublicacion { it.copy(guardado = respuesta.activo) }
            } catch (e: ApiException) {
                actualizarPublicacion { publicacion }
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun cambiarTextoComentario(texto: String) {
        _estado.value = _estado.value.copy(textoComentario = texto, errorComentario = null)
    }

    fun comentar() {
        val texto = _estado.value.textoComentario.trim()
        if (texto.length < 2) {
            _estado.value = _estado.value.copy(errorComentario = "Escribe un comentario de al menos 2 caracteres")
            return
        }
        if (_estado.value.enviandoComentario) return
        viewModelScope.launch {
            _estado.value = _estado.value.copy(enviandoComentario = true, errorComentario = null)
            try {
                val comentario = commentRepository.crear(publicacionId, texto)
                _estado.value = _estado.value.copy(
                    comentarios = _estado.value.comentarios + comentario,
                    textoComentario = "",
                    enviandoComentario = false
                )
                actualizarPublicacion {
                    it.copy(cantidadComentarios = it.cantidadComentarios + 1)
                }
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    enviandoComentario = false,
                    errorComentario = e.message ?: "No se pudo publicar el comentario"
                )
            }
        }
    }

    fun eliminarComentario(comentarioId: Long) {
        viewModelScope.launch {
            try {
                commentRepository.eliminar(comentarioId)
                _estado.value = _estado.value.copy(
                    comentarios = _estado.value.comentarios.filterNot { it.id == comentarioId }
                )
                actualizarPublicacion {
                    it.copy(cantidadComentarios = (it.cantidadComentarios - 1).coerceAtLeast(0))
                }
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun eliminarPublicacion() {
        if (_estado.value.eliminandoPublicacion) return
        viewModelScope.launch {
            _estado.value = _estado.value.copy(eliminandoPublicacion = true)
            try {
                postRepository.eliminar(publicacionId)
                _estado.value = _estado.value.copy(
                    eliminandoPublicacion = false,
                    publicacionEliminada = true
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    eliminandoPublicacion = false,
                    error = e.message ?: "No se pudo eliminar la publicación"
                )
            }
        }
    }

    private fun actualizarPublicacion(transformacion: (PublicacionDetalle) -> PublicacionDetalle) {
        val actual = _estado.value.publicacion ?: return
        _estado.value = _estado.value.copy(publicacion = transformacion(actual))
    }

    companion object {
        fun fabrica(
            postRepository: PostRepository,
            commentRepository: CommentRepository,
            sessionManager: SessionManager,
            events: AppEvents
        ) = fabricaViewModel {
            PostDetailViewModel(postRepository, commentRepository, sessionManager, events)
        }
    }
}
