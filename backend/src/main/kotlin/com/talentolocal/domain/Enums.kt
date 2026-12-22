package com.talentolocal.domain

enum class Rol { USUARIO, ADMINISTRADOR }

enum class TipoContenido {
    TRABAJO_ACADEMICO,
    TALLER,
    PROYECTO,
    TUTORIAL,
    APUNTES,
    INVESTIGACION,
    RECURSO_EDUCATIVO,
    OTRO
}

enum class EstadoPublicacion { ACTIVA, INACTIVA, ELIMINADA }
