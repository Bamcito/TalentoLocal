package com.talentolocal.app.data

import com.talentolocal.app.core.network.ActualizarPerfilRequest
import com.talentolocal.app.core.network.AuthResponse
import com.talentolocal.app.core.network.Categoria
import com.talentolocal.app.core.network.Comentario
import com.talentolocal.app.core.network.CrearComentarioRequest
import com.talentolocal.app.core.network.CrearPublicacionRequest
import com.talentolocal.app.core.network.Etiqueta
import com.talentolocal.app.core.network.InteraccionResponse
import com.talentolocal.app.core.network.LoginRequest
import com.talentolocal.app.core.network.PageResponse
import com.talentolocal.app.core.network.PerfilPublico
import com.talentolocal.app.core.network.PublicacionDetalle
import com.talentolocal.app.core.network.PublicacionResumen
import com.talentolocal.app.core.network.RegistroRequest
import com.talentolocal.app.core.network.TalentoApi
import com.talentolocal.app.core.network.Usuario
import com.talentolocal.app.core.network.apiCall
import com.talentolocal.app.core.session.SessionManager
import kotlinx.serialization.json.Json

class AuthRepository(
    private val api: TalentoApi,
    private val json: Json,
    private val sessionManager: SessionManager
) {
    suspend fun registrar(nombre: String, correo: String, password: String): AuthResponse {
        val respuesta = apiCall(json) {
            api.registrar(RegistroRequest(nombre.trim(), correo.trim().lowercase(), password))
        }
        sessionManager.iniciarSesion(respuesta.token, respuesta.usuario)
        return respuesta
    }

    suspend fun iniciarSesion(correo: String, password: String): AuthResponse {
        val respuesta = apiCall(json) {
            api.iniciarSesion(LoginRequest(correo.trim().lowercase(), password))
        }
        sessionManager.iniciarSesion(respuesta.token, respuesta.usuario)
        return respuesta
    }

    suspend fun cerrarSesion() {
        sessionManager.cerrarSesion()
    }
}

class UserRepository(
    private val api: TalentoApi,
    private val json: Json
) {
    suspend fun miPerfil(): Usuario = apiCall(json) { api.miPerfil() }

    suspend fun actualizarPerfil(request: ActualizarPerfilRequest): Usuario =
        apiCall(json) { api.actualizarMiPerfil(request) }

    suspend fun perfilPublico(id: Long): PerfilPublico = apiCall(json) { api.perfilPublico(id) }

    suspend fun misPublicaciones(pagina: Int = 0, tamano: Int = 20): PageResponse<PublicacionResumen> =
        apiCall(json) { api.misPublicaciones(pagina, tamano) }

    suspend fun publicacionesDeUsuario(id: Long, pagina: Int = 0, tamano: Int = 20): PageResponse<PublicacionResumen> =
        apiCall(json) { api.publicacionesDeUsuario(id, pagina, tamano) }
}

class PostRepository(
    private val api: TalentoApi,
    private val json: Json,
    private val events: AppEvents
) {
    suspend fun feed(
        texto: String? = null,
        categoriaId: Long? = null,
        tipo: String? = null,
        pagina: Int = 0,
        tamano: Int = 10
    ): PageResponse<PublicacionResumen> = apiCall(json) {
        api.feed(texto, categoriaId, tipo, pagina, tamano)
    }

    suspend fun detalle(id: Long): PublicacionDetalle = apiCall(json) { api.detallePublicacion(id) }

    suspend fun crear(request: CrearPublicacionRequest): PublicacionDetalle {
        val publicacion = apiCall(json) { api.crearPublicacion(request) }
        events.notificarPublicaciones()
        return publicacion
    }

    suspend fun actualizar(id: Long, request: CrearPublicacionRequest): PublicacionDetalle {
        val publicacion = apiCall(json) { api.actualizarPublicacion(id, request) }
        events.notificarPublicaciones()
        return publicacion
    }

    suspend fun eliminar(id: Long) {
        apiCall(json) { api.eliminarPublicacion(id) }
        events.notificarPublicaciones()
        events.notificarGuardados()
    }

    suspend fun darMeGusta(id: Long): InteraccionResponse = apiCall(json) { api.darMeGusta(id) }

    suspend fun quitarMeGusta(id: Long): InteraccionResponse = apiCall(json) { api.quitarMeGusta(id) }

    suspend fun guardar(id: Long): InteraccionResponse {
        val respuesta = apiCall(json) { api.guardarPublicacion(id) }
        events.notificarGuardados()
        return respuesta
    }

    suspend fun quitarGuardada(id: Long): InteraccionResponse {
        val respuesta = apiCall(json) { api.quitarGuardada(id) }
        events.notificarGuardados()
        return respuesta
    }

    suspend fun guardadas(pagina: Int = 0, tamano: Int = 20): PageResponse<PublicacionResumen> =
        apiCall(json) { api.publicacionesGuardadas(pagina, tamano) }
}

class CommentRepository(
    private val api: TalentoApi,
    private val json: Json
) {
    suspend fun listar(postId: Long): PageResponse<Comentario> =
        apiCall(json) { api.comentarios(postId) }

    suspend fun crear(postId: Long, contenido: String): Comentario =
        apiCall(json) { api.crearComentario(postId, CrearComentarioRequest(contenido.trim())) }

    suspend fun eliminar(commentId: Long) = apiCall(json) { api.eliminarComentario(commentId) }
}

class CatalogRepository(
    private val api: TalentoApi,
    private val json: Json
) {
    suspend fun categorias(): List<Categoria> = apiCall(json) { api.categorias() }
    suspend fun etiquetas(): List<Etiqueta> = apiCall(json) { api.etiquetas() }
}
