package ru.ifmo.se.livecoding.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import ru.ifmo.se.livecoding.application.editor.EditorSettings
import java.time.Duration

@ConfigurationProperties(prefix = "app.live-coding.editor")
data class EditorProperties(
    override val maxDocumentLength: Int,
    override val historyTailSize: Int,
    override val maxResyncOperations: Int,
    override val idleTimeout: Duration,
    val maxMessageSize: Int,
    val maxViolations: Int,
    val sendTimeLimit: Duration,
    val sendBufferSize: Int,
    val allowedOrigins: List<String>,
) : EditorSettings
