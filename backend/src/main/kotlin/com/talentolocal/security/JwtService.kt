package com.talentolocal.security

import com.talentolocal.domain.Usuario
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${app.jwt.secret}") secret: String,
    @Value("\${app.jwt.expiration-ms}") val expirationMs: Long
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(StandardCharsets.UTF_8))

    fun generar(usuario: Usuario): String {
        val ahora = Instant.now()
        return Jwts.builder()
            .subject(usuario.id.toString())
            .claim("correo", usuario.correo)
            .claim("rol", usuario.rol.name)
            .issuedAt(Date.from(ahora))
            .expiration(Date.from(ahora.plusMillis(expirationMs)))
            .signWith(key)
            .compact()
    }

    fun extraerUsuarioId(token: String): Long? = try {
        Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
            .subject
            ?.toLongOrNull()
    } catch (_: Exception) {
        null
    }
}
