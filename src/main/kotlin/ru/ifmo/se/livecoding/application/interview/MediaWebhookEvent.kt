package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.PersonId

sealed interface MediaWebhookEvent {
    data class ParticipantJoined(
        val interviewId: InterviewId,
        val personId: PersonId,
    ) : MediaWebhookEvent

    data class ParticipantLeft(
        val interviewId: InterviewId,
        val personId: PersonId,
    ) : MediaWebhookEvent

    data class RecordingEnded(
        val interviewId: InterviewId,
        val egressId: String,
        val videoS3key: String?,
    ) : MediaWebhookEvent

    data object Ignored : MediaWebhookEvent
}
