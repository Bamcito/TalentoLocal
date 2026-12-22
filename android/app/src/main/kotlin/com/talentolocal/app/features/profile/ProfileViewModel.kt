package com.talentolocal.app.features.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ActualizarPerfilRequest
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.network.PublicacionResumen
import com.talentolocal.app.core.session.SessionManager
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.AppEvents
import com.talentolocal.app.data.PostRepository
import com.talentolocal.app.data.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PerfilVista(
    val id: Long,
    val nombre: String,
    val correo: String? = null,
    val fotoUrl: String? = null,
    val biografia: String? = null,
    val institucion: String? = null,
    val carrera: String? = null,
    val ciudad: String? = null,
    val fechaRegistro: String? = null,
    val rol: String = "USUARIO"
)

data class ProfileUiState(
    val perfil: PerfilVista? = null,
    val publicaciones: List<PublicacionResumen> = emptyList(),
    val cargando: Boolean = true,
    val error: String? = null
)

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val postRepository: PostRepository,
    events: AppEvents
) : ViewModel() {

    private val _estado = MutableStateFlow(ProfileUiState())
    val estado: StateFlow<ProfileUiState> = _estado.asStateFlow()

    private var usuarioId: Long? = null

    init {
        viewModelScope.launch {
            events.publicacionesCambiaron.collect { cargar(usuarioId) }
        }
        viewModelScope.launch {
            events.perfilesCambiaron.collect { cargar(usuarioId) }
        }
    }

    fun cargar(id: Long? = null) {
        usuarioId = id
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val perfil = if (id == null) {
                    val usuario = userRepository.miPerfil()
                    PerfilVista(
                        id = usuario.id,
                        nombre = usuario.nombre,
                        correo = usuario.correo,
                        fotoUrl = usuario.fotoUrl,
                        biografia = usuario.biografia,
                        institucion = usuario.institucion,
                        carrera = usuario.carrera,
                        ciudad = usuario.ciudad,
                        fechaRegistro = usuario.fechaRegistro,
                        rol = usuario.rol
                    )
                } else {
                    val publico = userRepository.perfilPublico(id)
                    PerfilVista(
                        id = publico.id,
                        nombre = publico.nombre,
                        fotoUrl = publico.fotoUrl,
                        biografia = publico.biografia,
                        institucion = publico.institucion,
                        carrera = publico.carrera,
                        ciudad = publico.ciudad,
                        fechaRegistro = publico.fechaRegistro
                    )
                }
                val publicaciones = userRepository
                    .publicacionesDeUsuario(perfil.id, pagina = 0, tamano = 30)
                    .contenido
                _estado.value = ProfileUiState(
                    perfil = perfil,
                    publicaciones = publicaciones,
                    cargando = false
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    cargando = false,
                    error = e.message ?: "No se pudo cargar el perfil"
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

    fun alternarGuardado(id: Long) {
        val actual = _estado.value.publicaciones.firstOrNull { it.id == id } ?: return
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
            publicaciones = _estado.value.publicaciones.map { if (it.id == publicacion.id) publicacion else it }
        )
    }

    companion object {
        fun fabrica(userRepository: UserRepository, postRepository: PostRepository, events: AppEvents) = fabricaViewModel {
            ProfileViewModel(userRepository, postRepository, events)
        }
    }
}

data class EditProfileUiState(
    val nombre: String = "",
    val correo: String = "",
    val biografia: String = "",
    val fotoUrl: String = "",
    val institucion: String = "",
    val carrera: String = "",
    val ciudad: String = "",
    val cargando: Boolean = true,
    val guardando: Boolean = false,
    val error: String? = null,
    val guardado: Boolean = false
)

class EditProfileViewModel(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager,
    private val events: AppEvents
) : ViewModel() {

    private val _estado = MutableStateFlow(EditProfileUiState())
    val estado: StateFlow<EditProfileUiState> = _estado.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _estado.value = _estado.value.copy(cargando = true, error = null)
            try {
                val usuario = userRepository.miPerfil()
                _estado.value = EditProfileUiState(
                    nombre = usuario.nombre,
                    correo = usuario.correo.orEmpty(),
                    biografia = usuario.biografia.orEmpty(),
                    fotoUrl = usuario.fotoUrl.orEmpty(),
                    institucion = usuario.institucion.orEmpty(),
                    carrera = usuario.carrera.orEmpty(),
                    ciudad = usuario.ciudad.orEmpty(),
                    cargando = false
                )
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(cargando = false, error = e.message)
            }
        }
    }

    fun cambiarNombre(valor: String) = actualizar { copy(nombre = valor) }
    fun cambiarCorreo(valor: String) = actualizar { copy(correo = valor) }
    fun cambiarBiografia(valor: String) = actualizar { copy(biografia = valor) }
    fun cambiarFotoUrl(valor: String) = actualizar { copy(fotoUrl = valor) }
    fun cambiarInstitucion(valor: String) = actualizar { copy(institucion = valor) }
    fun cambiarCarrera(valor: String) = actualizar { copy(carrera = valor) }
    fun cambiarCiudad(valor: String) = actualizar { copy(ciudad = valor) }

    fun guardar() {
        val estado = _estado.value
        when {
            estado.nombre.trim().length < 2 -> {
                _estado.value = estado.copy(error = "El nombre debe tener al menos 2 caracteres")
                return
            }
            !estado.correo.contains("@") -> {
                _estado.value = estado.copy(error = "Ingresa un correo válido")
                return
            }
            estado.guardando -> return
        }
        viewModelScope.launch {
            _estado.value = estado.copy(guardando = true, error = null)
            try {
                val usuario = userRepository.actualizarPerfil(
                    ActualizarPerfilRequest(
                        nombre = estado.nombre.trim(),
                        correo = estado.correo.trim().lowercase(),
                        biografia = estado.biografia.trim().takeIf { it.isNotBlank() },
                        fotoUrl = estado.fotoUrl.trim().takeIf { it.isNotBlank() },
                        institucion = estado.institucion.trim().takeIf { it.isNotBlank() },
                        carrera = estado.carrera.trim().takeIf { it.isNotBlank() },
                        ciudad = estado.ciudad.trim().takeIf { it.isNotBlank() }
                    )
                )
                sessionManager.actualizarNombre(usuario.nombre)
                events.notificarPerfil()
                _estado.value = _estado.value.copy(guardando = false, guardado = true)
            } catch (e: ApiException) {
                _estado.value = _estado.value.copy(
                    guardando = false,
                    error = e.erroresCampo?.values?.firstOrNull() ?: e.message
                )
            }
        }
    }

    fun consumirGuardado() {
        _estado.value = _estado.value.copy(guardado = false)
    }

    private fun actualizar(transformacion: EditProfileUiState.() -> EditProfileUiState) {
        _estado.value = _estado.value.transformacion().copy(error = null)
    }

    companion object {
        fun fabrica(
            userRepository: UserRepository,
            sessionManager: SessionManager,
            events: AppEvents
        ) = fabricaViewModel {
            EditProfileViewModel(userRepository, sessionManager, events)
        }
    }
}
