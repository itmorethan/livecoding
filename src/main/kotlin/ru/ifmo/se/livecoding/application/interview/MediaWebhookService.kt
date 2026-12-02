package ru.ifmo.se.livecoding.application.interview

import org.springframework.stereotype.Service

@Service
class MediaWebhookService(
    private val mediaWebhookParser: MediaWebhookParser,
    private val interviewRecordingService: InterviewRecordingService,
) {
    fun handle(
        body: String,
        authorization: String?,
    ) {
        when (val event = mediaWebhookParser.parse(body, authorization)) {
            is MediaWebhookEvent.ParticipantJoined -> {
                interviewRecordingService.onParticipantJoined(event.interviewId, event.personId)
            }

            is MediaWebhookEvent.ParticipantLeft -> {
                interviewRecordingService.onParticipantLeft(event.interviewId, event.personId)
            }

            is MediaWebhookEvent.RecordingEnded -> {
                interviewRecordingService.onRecordingEnded(event.interviewId, event.egressId, event.videoS3key)
            }

            MediaWebhookEvent.Ignored -> {
                Unit
            }
        }
    }
}
