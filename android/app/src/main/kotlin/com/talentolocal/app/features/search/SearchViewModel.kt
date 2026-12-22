package com.talentolocal.app.features.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.Categoria
import com.talentolocal.app.core.network.PublicacionResumen
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.CatalogRepository
import com.talentolocal.app.data.PostRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SearchUiState(
    val consulta: String = "",
    val categoriaId: Long? = null,
    val tipo: String? = null,
    val categorias: List<Categoria> = emptyList(),
    val resultados: List<PublicacionResumen> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null,
    val busquedaRealizada: Boolean = false
)

class SearchViewModel(
    private val postRepository: PostRepository,
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(SearchUiState())
    val estado: StateFlow<SearchUiState> = _estado.asStateFlow()

    private var debounce: Job? = null

    init {
        viewModelScope.launch {
            try {
                val categorias = catalogRepository.categorias()
                _estado.value = _estado.value.copy(categorias = categorias)
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(error = e.message)
            }
            buscar()
        }
    }

    fun cambiarConsulta(valor: String) {
        _estado.value = _estado.value.copy(consulta = valor)
        debounce?.cancel()
        debounce = viewModelScope.launch {
            delay(350)
            buscar()
        }
    }

    fun cambiarCategoria(id: Long?) {
        _estado.value = _estado.value.copy(categoriaId = id)
        buscar()
    }

    fun cambiarTipo(tipo: String?) {
        _estado.value = _estado.value.copy(tipo = tipo)
        buscar()
    }

    fun limpiarFiltros() {
        _estado.value = _estado.value.copy(consulta = "", categoriaId = null, tipo = null)
        buscar()
    }

    fun buscar() {
        debounce?.cancel()
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val respuesta = postRepository.feed(
                    texto = _estado.value.consulta.trim().takeIf { it.isNotBlank() },
                    categoriaId = _estado.value.categoriaId,
                    tipo = _estado.value.tipo,
                    pagina = 0,
                    tamano = 30
                )
                _estado.value = _estado.value.copy(
                    resultados = respuesta.contenido,
                    cargando = false,
                    busquedaRealizada = true
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudo realizar la búsqueda",
                    busquedaRealizada = true
                )
            }
        }
    }

    fun alternarMeGusta(id: Long) {
        val actual = _estado.value.resultados.firstOrNull { it.id == id } ?: return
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

    fun alternarGuardado(id: Long) {
        val actual = _estado.value.resultados.firstOrNull { it.id == id } ?: return
        actualizar(actual.copy(guardado = !actual.guardado))
        viewModelScope.launch {
            try {
                val respuesta = if (actual.guardado) postRepository.quitarGuardada(id) else postRepository.guardar(id)
                actualizar(actual.copy(guardado = respuesta.activo))
            } catch (e: ApiException) {
                actualizar(actual)
                _estado.value = _estado.value.copy(error = e.message)
            }
        }
    }

    private fun actualizar(publicacion: PublicacionResumen) {
        _estado.value = _estado.value.copy(
            resultados = _estado.value.resultados.map { if (it.id == publicacion.id) publicacion else it }
        )
    }

    companion object {
        fun fabrica(postRepository: PostRepository, catalogRepository: CatalogRepository) = fabricaViewModel {
            SearchViewModel(postRepository, catalogRepository)
        }
    }
}
