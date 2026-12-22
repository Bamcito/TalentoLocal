package com.talentolocal.app.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

class AppEvents {
    private val _publicacionesCambiaron = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val publicacionesCambiaron = _publicacionesCambiaron.asSharedFlow()

    private val _guardadosCambiaron = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val guardadosCambiaron = _guardadosCambiaron.asSharedFlow()

    private val _perfilesCambiaron = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val perfilesCambiaron = _perfilesCambiaron.asSharedFlow()

    fun notificarPublicaciones() {
        _publicacionesCambiaron.tryEmit(Unit)
    }

    fun notificarGuardados() {
        _guardadosCambiaron.tryEmit(Unit)
    }

    fun notificarPerfil() {
        _perfilesCambiaron.tryEmit(Unit)
    }
}
