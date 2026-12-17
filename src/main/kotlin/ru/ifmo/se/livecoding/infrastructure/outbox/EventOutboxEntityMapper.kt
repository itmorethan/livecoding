package ru.ifmo.se.livecoding.infrastructure.outbox

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.common.Event
import ru.ifmo.se.livecoding.domain.interview.InterviewCancelledEvent
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantInvitedEvent
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRemovedEvent
import tools.jackson.databind.ObjectMapper
import java.time.Instant
import java.util.UUID

@Component
class EventOutboxEntityMapper(
    private val objectMapper: ObjectMapper,
) {
    fun toEntity(event: Event): EventOutboxEntity {
        val (eventType, payloadObj) =
            when (event) {
                is InterviewCancelledEvent -> {
                    INTERVIEW_CANCELLED to
                        InterviewCancelledPayload(
                            interviewId = event.interviewId.value,
                            candidateId = event.candidateId.value,
                            teamleadId = event.teamleadId.value,
                            participantIds = event.participantIds.map { it.value },
                            vacancyTitle = event.vacancyTitle,
                            actorId = event.actorId?.value,
                        )
                }

                is InterviewParticipantInvitedEvent -> {
                    INTERVIEW_PARTICIPANT_INVITED to
                        InterviewParticipantInvitedPayload(
                            interviewId = event.interviewId.value,
                            participantId = event.participantId.value,
                            vacancyTitle = event.vacancyTitle,
                            scheduledStart = event.scheduledStart,
                            actorId = event.actorId?.value,
                        )
                }

                is InterviewParticipantRemovedEvent -> {
                    INTERVIEW_PARTICIPANT_REMOVED to
                        InterviewParticipantRemovedPayload(
                            interviewId = event.interviewId.value,
                            participantId = event.participantId.value,
                            vacancyTitle = event.vacancyTitle,
                            actorId = event.actorId?.value,
                        )
                }

                else -> {
                    throw IllegalArgumentException("Unsupported event type: ${event::class.qualifiedName}")
                }
            }

        return EventOutboxEntity(
            id = event.eventId,
            eventType = eventType,
            payload = objectMapper.writeValueAsString(payloadObj),
            occurredAt = event.occurredAt,
        )
    }

    private data class InterviewCancelledPayload(
        val interviewId: UUID,
        val candidateId: UUID,
        val teamleadId: UUID,
        val participantIds: List<UUID>,
        val vacancyTitle: String,
        val actorId: UUID?,
    )

    private data class InterviewParticipantInvitedPayload(
        val interviewId: UUID,
        val participantId: UUID,
        val vacancyTitle: String,
        val scheduledStart: Instant,
        val actorId: UUID?,
    )

    private data class InterviewParticipantRemovedPayload(
        val interviewId: UUID,
        val participantId: UUID,
        val vacancyTitle: String,
        val actorId: UUID?,
    )

    companion object {
        const val INTERVIEW_CANCELLED = "INTERVIEW_CANCELLED"
        const val INTERVIEW_PARTICIPANT_INVITED = "INTERVIEW_PARTICIPANT_INVITED"
        const val INTERVIEW_PARTICIPANT_REMOVED = "INTERVIEW_PARTICIPANT_REMOVED"
    }
}
