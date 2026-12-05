package ru.ifmo.se.livecoding.infrastructure.security.jwt

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import java.nio.charset.StandardCharsets
import java.time.Instant
import java.util.Date
import javax.crypto.SecretKey

@Component
class RecorderTokenService(
    properties: RecorderTokenProperties,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(properties.recorderSecret.toByteArray(StandardCharsets.UTF_8))

    fun issue(
        interviewId: InterviewId,
        expiresAt: Instant,
    ): String =
        Jwts
            .builder()
            .subject(RECORDER_SUBJECT)
            .claim(INTERVIEW_ID_CLAIM, interviewId.toString())
            .issuedAt(Date())
            .expiration(Date.from(expiresAt))
            .signWith(key)
            .compact()

    fun validateAndGetInterviewId(token: String): InterviewId? =
        try {
            val claims =
                Jwts
                    .parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .payload
            if (claims.subject == RECORDER_SUBJECT) {
                claims.get(INTERVIEW_ID_CLAIM, String::class.java)?.let(InterviewId::fromOrNull)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }

    private companion object {
        private const val RECORDER_SUBJECT = "recorder"
        private const val INTERVIEW_ID_CLAIM = "interviewId"
    }
}
