package ru.ifmo.se.livecoding.infrastructure.security.jwt

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "security.jwt")
data class RecorderTokenProperties(
    val recorderSecret: String,
)
