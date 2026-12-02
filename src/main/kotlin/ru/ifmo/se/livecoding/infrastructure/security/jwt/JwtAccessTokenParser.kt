package ru.ifmo.se.livecoding.infrastructure.security.jwt

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.nio.charset.StandardCharsets
import javax.crypto.SecretKey

@Component
class JwtAccessTokenParser(
    properties: JwtProperties,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(properties.secret.toByteArray(StandardCharsets.UTF_8))

    fun validateAndGetPersonId(token: String): PersonId? =
        try {
            Jwts
                .parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .payload
                .subject
                ?.let(PersonId::fromOrNull)
        } catch (_: Exception) {
            null
        }
}
