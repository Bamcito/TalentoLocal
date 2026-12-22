package com.talentolocal.app.features.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.PublicacionResumen
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.AppEvents
import com.talentolocal.app.data.PostRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class FeedUiState(
    val publicaciones: List<PublicacionResumen> = emptyList(),
    val cargando: Boolean = true,
    val cargandoMas: Boolean = false,
    val error: String? = null,
    val pagina: Int = 0,
    val ultima: Boolean = false
)

class FeedViewModel(
    private val postRepository: PostRepository,
    events: AppEvents
) : ViewModel() {

    private val _estado = MutableStateFlow(FeedUiState())
    val estado: StateFlow<FeedUiState> = _estado.asStateFlow()

    private var trabajoCarga: Job? = null

    init {
        cargarInicial()
        viewModelScope.launch {
            events.publicacionesCambiaron.collect { cargarInicial(silencioso = true) }
        }
    }

    fun cargarInicial(silencioso: Boolean = false) {
        if (trabajoCarga?.isActive == true) return
        trabajoCarga = viewModelScope.launch {
            _estado.value = _estado.value.copy(
                cargando = !silencioso || _estado.value.publicaciones.isEmpty(),
                error = null
            )
            try {
                val respuesta = postRepository.feed(pagina = 0, tamano = TAMANO)
                _estado.value = FeedUiState(
                    publicaciones = respuesta.contenido,
                    cargando = false,
                    pagina = respuesta.pagina,
                    ultima = respuesta.ultima
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudo cargar el feed"
                )
            }
        }
    }

    fun cargarMas() {
        val actual = _estado.value
        if (actual.cargando || actual.cargandoMas || actual.ultima) return
        viewModelScope.launch {
            _estado.value = actual.copy(cargandoMas = true, error = null)
            try {
                val respuesta = postRepository.feed(pagina = actual.pagina + 1, tamano = TAMANO)
                val combinadas = (actual.publicaciones + respuesta.contenido).distinctBy { it.id }
                _estado.value = actual.copy(
                    publicaciones = combinadas,
                    cargandoMas = false,
                    pagina = respuesta.pagina,
                    ultima = respuesta.ultima
                )
            } catch (e: ApiException) {
                _estado.value = actual.copy(
                    cargandoMas = false,
                    error = e.message ?: "No se pudieron cargar más publicaciones"
                )
            }
        }
    }

    fun alternarMeGusta(id: Long) {
        val actual = _estado.value.publicaciones.firstOrNull { it.id == id } ?: return
        actualizarLocal(
            actual.copy(
                meGusta = !actual.meGusta,
                cantidadMeGusta = (actual.cantidadMeGusta + if (actual.meGusta) -1 else 1).coerceAtLeast(0)
            )
        )
        viewModelScope.launch {
            try {
                val respuesta = if (actual.meGusta) {
                    postRepository.quitarMeGusta(id)
                } else {
                    postRepository.darMeGusta(id)
                }
                actualizarLocal(
                    actual.copy(meGusta = respuesta.activo, cantidadMeGusta = respuesta.cantidad)
                )
            } catch (e: ApiException) {
                actualizarLocal(actual)
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun alternarGuardado(id: Long) {
        val actual = _estado.value.publicaciones.firstOrNull { it.id == id } ?: return
        actualizarLocal(actual.copy(guardado = !actual.guardado))
        viewModelScope.launch {
            try {
                val respuesta = if (actual.guardado) {
                    postRepository.quitarGuardada(id)
                } else {
                    postRepository.guardar(id)
                }
                actualizarLocal(actual.copy(guardado = respuesta.activo))
            } catch (e: ApiException) {
                actualizarLocal(actual)
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun limpiarError() {
        _estado.value = _estado.value.copy(error = null)
    }

    private fun actualizarLocal(publicacion: PublicacionResumen) {
        _estado.value = _estado.value.copy(
            publicaciones = _estado.value.publicaciones.map {
                if (it.id == publicacion.id) publicacion else it
            }
        )
    }

    companion object {
        private const val TAMANO = 10

        fun fabrica(postRepository: PostRepository, events: AppEvents) = fabricaViewModel {
            FeedViewModel(postRepository, events)
        }
    }
}
