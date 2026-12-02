package ru.ifmo.se.livecoding.presentation.editor

import org.slf4j.LoggerFactory
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.TextMessage
import org.springframework.web.socket.WebSocketSession
import org.springframework.web.socket.handler.ConcurrentWebSocketSessionDecorator
import org.springframework.web.socket.handler.TextWebSocketHandler
import ru.ifmo.se.livecoding.application.editor.EditorCloseCode
import ru.ifmo.se.livecoding.application.editor.EditorErrorCode
import ru.ifmo.se.livecoding.application.editor.EditorEvent
import ru.ifmo.se.livecoding.application.editor.EditorPrincipal
import ru.ifmo.se.livecoding.application.editor.EditorSession
import ru.ifmo.se.livecoding.application.editor.EditorSessionService
import ru.ifmo.se.livecoding.domain.common.DomainConflictException
import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.infrastructure.config.EditorProperties
import ru.ifmo.se.livecoding.infrastructure.websocket.EditorHandshakeInterceptor
import tools.jackson.databind.ObjectMapper
import java.time.Clock

@Component
class EditorWebSocketHandler(
    private val editorSessionService: EditorSessionService,
    private val editorMessageParser: EditorMessageParser,
    private val editorMessageMapper: EditorMessageMapper,
    private val editorProperties: EditorProperties,
    private val objectMapper: ObjectMapper,
    private val clock: Clock,
) : TextWebSocketHandler() {
    private val log = LoggerFactory.getLogger(EditorWebSocketHandler::class.java)

    override fun afterConnectionEstablished(session: WebSocketSession) {
        val connection =
            WebSocketEditorConnection(
                session =
                    ConcurrentWebSocketSessionDecorator(
                        session,
                        editorProperties.sendTimeLimit.toMillis().toInt(),
                        editorProperties.sendBufferSize,
                        ConcurrentWebSocketSessionDecorator.OverflowStrategy.TERMINATE,
                    ),
                objectMapper = objectMapper,
                editorMessageMapper = editorMessageMapper,
                maxViolations = editorProperties.maxViolations,
                clock = clock,
            )
        session.attributes[CONNECTION_ATTRIBUTE] = connection

        val interviewId = session.attributes[EditorHandshakeInterceptor.INTERVIEW_ID_ATTRIBUTE] as InterviewId
        val principal = session.attributes[EditorHandshakeInterceptor.PRINCIPAL_ATTRIBUTE] as EditorPrincipal

        try {
            session.attributes[EDITOR_SESSION_ATTRIBUTE] = editorSessionService.connect(interviewId, principal, connection)
        } catch (_: DomainConflictException) {
            connection.close(EditorCloseCode.ROOM_CLOSED)
        } catch (_: DomainNotFoundException) {
            connection.close(EditorCloseCode.ROOM_CLOSED)
        } catch (_: AccessDeniedException) {
            connection.closeSilently(CloseStatus.POLICY_VIOLATION)
        } catch (ex: Exception) {
            log.error("Failed to connect to the editor of interview {}", interviewId, ex)
            connection.closeSilently(CloseStatus.SERVER_ERROR)
        }
    }

    override fun handleTextMessage(
        session: WebSocketSession,
        message: TextMessage,
    ) {
        val connection = session.attributes[CONNECTION_ATTRIBUTE] as? WebSocketEditorConnection ?: return
        val editorSession = session.attributes[EDITOR_SESSION_ATTRIBUTE] as? EditorSession ?: return
        connection.touch()

        val clientMessage =
            try {
                editorMessageParser.parse(message.payload)
            } catch (ex: EditorMessageException) {
                connection.send(EditorEvent.Error(EditorErrorCode.BAD_MESSAGE, ex.message.orEmpty(), ex.opId))
                return
            }

        try {
            when (clientMessage) {
                is EditorClientMessage.Op -> {
                    editorSessionService.applyOperation(
                        editorSession,
                        clientMessage.revision,
                        clientMessage.opId,
                        clientMessage.operation,
                    )
                }

                is EditorClientMessage.Resync -> {
                    editorSessionService.resync(editorSession, clientMessage.revision)
                }

                is EditorClientMessage.CursorUpdate -> {
                    editorSessionService.moveCursor(editorSession, clientMessage.revision, clientMessage.ranges)
                }

                is EditorClientMessage.Language -> {
                    editorSessionService.changeLanguage(editorSession, clientMessage.languageId)
                }

                EditorClientMessage.Ping -> {
                    connection.send(EditorEvent.Pong)
                }
            }
        } catch (ex: Exception) {
            log.error("Failed to handle a message of the editor of interview {}", editorSession.interviewId, ex)
            connection.send(EditorEvent.Error(EditorErrorCode.INTERNAL_ERROR, "An unexpected internal server error occurred."))
        }
    }

    override fun handleTransportError(
        session: WebSocketSession,
        exception: Throwable,
    ) {
        log.debug("Transport error of the editor session {}: {}", session.id, exception.message)
    }

    override fun afterConnectionClosed(
        session: WebSocketSession,
        status: CloseStatus,
    ) {
        val editorSession = session.attributes[EDITOR_SESSION_ATTRIBUTE] as? EditorSession ?: return
        editorSessionService.disconnect(editorSession)
    }

    private companion object {
        private const val CONNECTION_ATTRIBUTE = "editorConnection"
        private const val EDITOR_SESSION_ATTRIBUTE = "editorSession"
    }
}
