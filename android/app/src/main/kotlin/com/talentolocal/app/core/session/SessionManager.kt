package com.talentolocal.app.core.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.talentolocal.app.core.network.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

private val Context.sesionDataStore by preferencesDataStore(name = "sesion_talentolocal")

data class SesionGuardada(
    val token: String,
    val usuarioId: Long,
    val nombre: String
)

sealed interface SessionState {
    data object Cargando : SessionState
    data object SinSesion : SessionState
    data class ConSesion(val usuarioId: Long, val nombre: String) : SessionState
}

class TokenStore(private val context: Context) {

    suspend fun leer(): SesionGuardada? {
        val preferencias = context.sesionDataStore.data.first()
        val token = preferencias[CLAVE_TOKEN] ?: return null
        val usuarioId = preferencias[CLAVE_USUARIO_ID] ?: return null
        return SesionGuardada(
            token = token,
            usuarioId = usuarioId,
            nombre = preferencias[CLAVE_NOMBRE] ?: "Usuario"
        )
    }

    suspend fun guardar(token: String, usuarioId: Long, nombre: String) {
        context.sesionDataStore.edit { preferencias ->
            preferencias[CLAVE_TOKEN] = token
            preferencias[CLAVE_USUARIO_ID] = usuarioId
            preferencias[CLAVE_NOMBRE] = nombre
        }
    }

    suspend fun limpiar() {
        context.sesionDataStore.edit { it.clear() }
    }

    private companion object {
        val CLAVE_TOKEN = stringPreferencesKey("token")
        val CLAVE_USUARIO_ID = longPreferencesKey("usuario_id")
        val CLAVE_NOMBRE = stringPreferencesKey("nombre")
    }
}

class SessionManager(private val tokenStore: TokenStore) {

    private val _estado = MutableStateFlow<SessionState>(SessionState.Cargando)
    val estado: StateFlow<SessionState> = _estado.asStateFlow()

    @Volatile
    var token: String? = null
        private set

    @Volatile
    var usuarioId: Long? = null
        private set

    @Volatile
    var nombre: String? = null
        private set

    suspend fun inicializar() {
        val sesion = runCatching { tokenStore.leer() }.getOrNull()
        if (sesion == null) {
            token = null
            usuarioId = null
            nombre = null
            _estado.value = SessionState.SinSesion
        } else {
            token = sesion.token
            usuarioId = sesion.usuarioId
            nombre = sesion.nombre
            _estado.value = SessionState.ConSesion(sesion.usuarioId, sesion.nombre)
        }
    }

    suspend fun iniciarSesion(token: String, usuario: Usuario) {
        val id = usuario.id
        tokenStore.guardar(token, id, usuario.nombre)
        this.token = token
        this.usuarioId = id
        this.nombre = usuario.nombre
        _estado.value = SessionState.ConSesion(id, usuario.nombre)
    }

    suspend fun actualizarNombre(nombre: String) {
        val tokenActual = token ?: return
        val idActual = usuarioId ?: return
        tokenStore.guardar(tokenActual, idActual, nombre)
        this.nombre = nombre
        _estado.value = SessionState.ConSesion(idActual, nombre)
    }

    suspend fun cerrarSesion() {
        tokenStore.limpiar()
        token = null
        usuarioId = null
        nombre = null
        _estado.value = SessionState.SinSesion
    }
}
