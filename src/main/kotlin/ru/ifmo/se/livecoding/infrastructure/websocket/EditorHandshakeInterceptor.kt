package ru.ifmo.se.livecoding.infrastructure.websocket

import jakarta.servlet.http.HttpServletRequest
import org.springframework.http.HttpStatus
import org.springframework.http.server.ServerHttpRequest
import org.springframework.http.server.ServerHttpResponse
import org.springframework.http.server.ServletServerHttpRequest
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import org.springframework.web.socket.WebSocketHandler
import org.springframework.web.socket.server.HandshakeInterceptor
import ru.ifmo.se.common.security.jwt.AccessTokenCodec
import ru.ifmo.se.common.security.jwt.AccessTokenResolver
import ru.ifmo.se.livecoding.application.editor.EditorAccessService
import ru.ifmo.se.livecoding.application.editor.EditorPrincipal
import ru.ifmo.se.livecoding.domain.common.DomainConflictException
import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.infrastructure.security.jwt.RecorderTokenService

@Component
class EditorHandshakeInterceptor(
    private val editorAccessService: EditorAccessService,
    private val accessTokenCodec: AccessTokenCodec,
    private val recorderTokenService: RecorderTokenService,
) : HandshakeInterceptor {
    override fun beforeHandshake(
        request: ServerHttpRequest,
        response: ServerHttpResponse,
        wsHandler: WebSocketHandler,
        attributes: MutableMap<String, Any>,
    ): Boolean {
        val servletRequest = (request as? ServletServerHttpRequest)?.servletRequest
        if (servletRequest == null) {
            response.setStatusCode(HttpStatus.BAD_REQUEST)
            return false
        }

        val interviewId = InterviewId.fromOrNull(request.uri.path.substringAfterLast('/'))
        if (interviewId == null) {
            response.setStatusCode(HttpStatus.NOT_FOUND)
            return false
        }

        val principal = resolvePrincipal(servletRequest.getParameter(RECORDER_TOKEN_PARAMETER), servletRequest)
        if (principal == null) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED)
            return false
        }

        val status =
            try {
                editorAccessService.checkCanConnect(interviewId, principal)
                null
            } catch (_: DomainNotFoundException) {
                HttpStatus.NOT_FOUND
            } catch (_: AccessDeniedException) {
                HttpStatus.FORBIDDEN
            } catch (_: DomainConflictException) {
                HttpStatus.CONFLICT
            }
        if (status != null) {
            response.setStatusCode(status)
            return false
        }

        attributes[INTERVIEW_ID_ATTRIBUTE] = interviewId
        attributes[PRINCIPAL_ATTRIBUTE] = principal
        return true
    }

    override fun afterHandshake(
        request: ServerHttpRequest,
        response: ServerHttpResponse,
        wsHandler: WebSocketHandler,
        exception: Exception?,
    ) = Unit

    private fun resolvePrincipal(
        recorderToken: String?,
        request: HttpServletRequest,
    ): EditorPrincipal? {
        if (recorderToken != null) {
            return recorderTokenService.validateAndGetInterviewId(recorderToken)?.let(EditorPrincipal::Recorder)
        }
        return AccessTokenResolver
            .resolve(request)
            ?.let(accessTokenCodec::parse)
            ?.let { EditorPrincipal.Participant(PersonId(it.personId)) }
    }

    companion object {
        const val INTERVIEW_ID_ATTRIBUTE = "interviewId"
        const val PRINCIPAL_ATTRIBUTE = "editorPrincipal"
        private const val RECORDER_TOKEN_PARAMETER = "recorderToken"
    }
}
