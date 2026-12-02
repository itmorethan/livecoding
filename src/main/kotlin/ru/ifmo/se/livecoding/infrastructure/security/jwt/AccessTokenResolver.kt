package ru.ifmo.se.livecoding.infrastructure.security.jwt

import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpHeaders

object AccessTokenResolver {
    private const val ACCESS_TOKEN_COOKIE = "accessToken"
    private const val BEARER_PREFIX = "Bearer "

    fun resolve(request: HttpServletRequest): String? =
        request.cookies?.firstOrNull { it.name == ACCESS_TOKEN_COOKIE }?.value
            ?: request
                .getHeader(HttpHeaders.AUTHORIZATION)
                ?.takeIf { it.startsWith(BEARER_PREFIX) }
                ?.removePrefix(BEARER_PREFIX)
}
