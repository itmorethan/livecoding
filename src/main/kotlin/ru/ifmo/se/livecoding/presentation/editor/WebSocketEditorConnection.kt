package ru.ifmo.se.livecoding.presentation.editor

import org.slf4j.LoggerFactory
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import ru.ifmo.se.livecoding.application.editor.EditorCloseCode
import ru.ifmo.se.livecoding.application.editor.EditorConnection
import ru.ifmo.se.livecoding.application.editor.EditorErrorCode
import ru.ifmo.se.livecoding.application.editor.EditorEvent
import tools.jackson.databind.ObjectMapper
import java.time.Clock
import java.time.Instant
import java.util.concurrent.atomic.AtomicInteger

class WebSocketEditorConnection(
    private val session: WebSocketSession,
    private val objectMapper: ObjectMapper,
    private val editorMessageMapper: EditorMessageMapper,
    private val maxViolations: Int,
    private val clock: Clock,
) : EditorConnection {
    private val log = LoggerFactory.getLogger(WebSocketEditorConnection::class.java)
    private val violations = AtomicInteger()

    @Volatile
    override var lastActivityAt: Instant = clock.instant()
        private set

    fun touch() {
        lastActivityAt = clock.instant()
    }

    override fun send(event: EditorEvent) {
        if (!session.isOpen) {
            return
        }
        try {
            session.sendMessage(TextMessage(objectMapper.writeValueAsString(editorMessageMapper.toMessage(event))))
        } catch (ex: Exception) {
            log.debug("Failed to send a message to the editor session {}: {}", session.id, ex.message)
            closeSilently(CloseStatus.SERVER_ERROR)
            return
        }

        if (event is EditorEvent.Error && event.code != EditorErrorCode.INTERNAL_ERROR &&
            violations.incrementAndGet() > maxViolations
        ) {
            close(EditorCloseCode.VIOLATIONS)
        }
    }

    override fun close(code: EditorCloseCode) {
        closeSilently(CloseStatus(code.code, code.reason))
    }

    fun closeSilently(status: CloseStatus) {
        if (!session.isOpen) {
            return
        }
        try {
            session.close(status)
        } catch (ex: Exception) {
            log.debug("Failed to close the editor session {}: {}", session.id, ex.message)
        }
    }
}
