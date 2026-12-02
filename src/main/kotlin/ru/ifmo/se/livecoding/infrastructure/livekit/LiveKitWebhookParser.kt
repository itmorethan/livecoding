package ru.ifmo.se.livecoding.infrastructure.livekit

import io.livekit.server.WebhookReceiver
import livekit.LivekitEgress
import livekit.LivekitModels
import livekit.LivekitWebhook
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.interview.MediaWebhookEvent
import ru.ifmo.se.livecoding.application.interview.MediaWebhookParser
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.MediaWebhookSignatureException
import ru.ifmo.se.livecoding.domain.person.PersonId

@Component
class LiveKitWebhookParser(
    private val webhookReceiver: WebhookReceiver,
) : MediaWebhookParser {
    override fun parse(
        body: String,
        authorization: String?,
    ): MediaWebhookEvent {
        if (authorization.isNullOrBlank()) {
            throw MediaWebhookSignatureException()
        }

        val event =
            try {
                webhookReceiver.receive(body, authorization)
            } catch (_: Exception) {
                throw MediaWebhookSignatureException()
            }

        return when (event.event) {
            PARTICIPANT_JOINED -> participantEvent(event, MediaWebhookEvent::ParticipantJoined)
            PARTICIPANT_LEFT -> participantEvent(event, MediaWebhookEvent::ParticipantLeft)
            EGRESS_ENDED -> recordingEnded(event)
            else -> MediaWebhookEvent.Ignored
        }
    }

    private fun participantEvent(
        event: LivekitWebhook.WebhookEvent,
        factory: (InterviewId, PersonId) -> MediaWebhookEvent,
    ): MediaWebhookEvent {
        if (!event.hasParticipant() || event.participant.kind != LivekitModels.ParticipantInfo.Kind.STANDARD) {
            return MediaWebhookEvent.Ignored
        }
        val interviewId = InterviewId.fromOrNull(event.room.name) ?: return MediaWebhookEvent.Ignored
        val personId = PersonId.fromOrNull(event.participant.identity) ?: return MediaWebhookEvent.Ignored
        return factory(interviewId, personId)
    }

    private fun recordingEnded(event: LivekitWebhook.WebhookEvent): MediaWebhookEvent {
        if (!event.hasEgressInfo()) {
            return MediaWebhookEvent.Ignored
        }
        val egress = event.egressInfo
        val interviewId = InterviewId.fromOrNull(egress.roomName) ?: return MediaWebhookEvent.Ignored

        val videoS3key =
            egress.fileResultsList
                .firstOrNull { it.filename.isNotBlank() && it.size > 0 }
                ?.filename
                ?.takeIf { egress.status in SUCCESSFUL_STATUSES }

        return MediaWebhookEvent.RecordingEnded(
            interviewId = interviewId,
            egressId = egress.egressId,
            videoS3key = videoS3key,
        )
    }

    private companion object {
        private const val PARTICIPANT_JOINED = "participant_joined"
        private const val PARTICIPANT_LEFT = "participant_left"
        private const val EGRESS_ENDED = "egress_ended"

        private val SUCCESSFUL_STATUSES =
            setOf(
                LivekitEgress.EgressStatus.EGRESS_COMPLETE,
                LivekitEgress.EgressStatus.EGRESS_LIMIT_REACHED,
            )
    }
}
