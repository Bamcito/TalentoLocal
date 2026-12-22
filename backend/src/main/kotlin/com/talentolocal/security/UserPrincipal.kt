package com.talentolocal.security

import com.talentolocal.domain.Rol
import org.springframework.security.core.context.SecurityContextHolder

data class UserPrincipal(
    val id: Long,
    val correo: String,
    val rol: Rol
)

object CurrentUser {
    fun idOrNull(): Long? {
        val principal = SecurityContextHolder.getContext().authentication?.principal
        return (principal as? UserPrincipal)?.id
    }

    fun principalOrNull(): UserPrincipal? =
        SecurityContextHolder.getContext().authentication?.principal as? UserPrincipal
}
