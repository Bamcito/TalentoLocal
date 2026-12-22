package com.talentolocal.app.features.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.talentolocal.app.core.network.ApiException
import com.talentolocal.app.core.ui.fabricaViewModel
import com.talentolocal.app.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val error: String? = null
)

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _estado = MutableStateFlow(AuthUiState())
    val estado: StateFlow<AuthUiState> = _estado.asStateFlow()

    fun iniciarSesion(correo: String, password: String) {
        if (correo.isBlank() || password.isBlank()) {
            _estado.value = AuthUiState(error = "Complete el correo y la contraseña")
            return
        }
        if (!correo.contains("@")) {
            _estado.value = AuthUiState(error = "Ingrese un correo válido")
            return
        }
        ejecutar { authRepository.iniciarSesion(correo, password) }
    }

    fun registrarse(nombre: String, correo: String, password: String, confirmar: String) {
        when {
            nombre.trim().length < 2 -> {
                _estado.value = AuthUiState(error = "El nombre debe tener al menos 2 caracteres")
                return
            }
            !correo.contains("@") -> {
                _estado.value = AuthUiState(error = "Ingrese un correo válido")
                return
            }
            password.length < 8 -> {
                _estado.value = AuthUiState(error = "La contraseña debe tener al menos 8 caracteres")
                return
            }
            !password.any { it.isLetter() } || !password.any { it.isDigit() } -> {
                _estado.value = AuthUiState(error = "La contraseña debe incluir una letra y un número")
                return
            }
            password != confirmar -> {
                _estado.value = AuthUiState(error = "Las contraseñas no coinciden")
                return
            }
        }
        ejecutar { authRepository.registrar(nombre, correo, password) }
    }

    fun limpiarError() {
        if (_estado.value.error != null) {
            _estado.value = _estado.value.copy(error = null)
        }
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (_estado.value.cargando) return
        viewModelScope.launch {
            _estado.value = AuthUiState(cargando = true)
            try {
                accion()
                _estado.value = AuthUiState()
            } catch (e: ApiException) {
                _estado.value = AuthUiState(error = e.message ?: "Ocurrió un error")
            } catch (e: Exception) {
                _estado.value = AuthUiState(error = e.message ?: "Ocurrió un error inesperado")
            }
        }
    }

    companion object {
        fun fabrica(authRepository: AuthRepository) = fabricaViewModel {
            AuthViewModel(authRepository)
        }
    }
}
