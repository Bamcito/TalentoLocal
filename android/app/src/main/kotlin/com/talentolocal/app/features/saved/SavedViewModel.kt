package com.talentolocal.app.features.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.PublicacionResumen
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.AppEvents
import com.talentolocal.app.data.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SavedUiState(
    val publicaciones: List<PublicacionResumen> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class SavedViewModel(
    private val postRepository: PostRepository,
    events: AppEvents
) : ViewModel() {

    private val _estado = MutableStateFlow(SavedUiState())
    val estado: StateFlow<SavedUiState> = _estado.asStateFlow()

    init {
        cargar()
        viewModelScope.launch {
            events.guardadosCambiaron.collect { cargar(silencioso = true) }
        }
    }

    fun cargar(silencioso: Boolean = false) {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(
                cargando = !silencioso || _estado.value.publicaciones.isEmpty(),
                error = null
            )
            try {
                val respuesta = postRepository.guardadas(pagina = 0, tamano = 50)
                _estado.value = SavedUiState(publicaciones = respuesta.contenido, cargando = false)
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudieron cargar los guardados"
                )
            }
        }
    }

    fun alternarMeGusta(id: Long) {
        val actual = _estado.value.publicaciones.firstOrNull { it.id == id } ?: return
        actualizar(actual.copy(meGusta = !actual.meGusta, cantidadMeGusta = (actual.cantidadMeGusta + if (actual.meGusta) -1 else 1).coerceAtLeast(0)))
        viewModelScope.launch {
            try {
                val respuesta = if (actual.meGusta) postRepository.quitarMeGusta(id) else postRepository.darMeGusta(id)
                actualizar(actual.copy(meGusta = respuesta.activo, cantidadMeGusta = respuesta.cantidad))
            } catch (e: ApiException) {
                actualizar(actual)
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    fun quitarGuardada(id: Long) {
        val actual = _estado.value.publicaciones.firstOrNull { it.id == id } ?: return
        _estado.value = _estado.value.copy(
            publicaciones = _estado.value.publicaciones.filterNot { it.id == id }
        )
        viewModelScope.launch {
            try {
                postRepository.quitarGuardada(id)
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    publicaciones = (_estado.value.publicaciones + actual).sortedByDescending { it.fechaPublicacion },
                    error = e.message
                )
            }
        }
    }

    private fun actualizar(publicacion: PublicacionResumen) {
        _estado.value = _estado.value.copy(
            publicaciones = _estado.value.publicaciones.map { if (it.id == publicacion.id) publicacion else it }
        )
    }

    companion object {
        fun fabrica(postRepository: PostRepository, events: AppEvents) = fabricaViewModel {
            SavedViewModel(postRepository, events)
        }
    }
}
