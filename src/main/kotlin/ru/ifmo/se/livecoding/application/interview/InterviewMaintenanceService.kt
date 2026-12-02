package ru.ifmo.se.livecoding.application.interview

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import ru.ifmo.se.livecoding.application.common.EmailService
import ru.ifmo.se.livecoding.application.editor.EditorSessionService
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.RoomCloseReason
import ru.ifmo.se.livecoding.domain.person.PersonRepository

@Service
class InterviewMaintenanceService(
    private val interviewRoomService: InterviewRoomService,
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val personRepository: PersonRepository,
    private val editorSessionService: EditorSessionService,
    private val interviewRecordingStorage: InterviewRecordingStorage,
    private val emailService: EmailService,
    private val liveCodingSettings: LiveCodingSettings,
) {
    private val log = LoggerFactory.getLogger(InterviewMaintenanceService::class.java)

    fun closeExpiredRooms() {
        interviewRoomService.findRoomsToClose().forEach { interview ->
            runCatching { interviewRoomService.closeByTime(interview) }
                .onFailure { log.error("Failed to close the room of interview {}", interview.id, it) }
        }
    }

    fun finalizeClosedRooms() {
        interviewRoomService.findRoomsToFinalize().forEach { interview ->
            runCatching { interviewRoomService.finalize(interview.id, RoomCloseReason.of(interview.status)) }
                .onFailure { log.error("Failed to finalize the room of interview {}", interview.id, it) }
        }
    }

    fun remindMissingParticipants() {
        val missing = interviewParticipantRepository.markMissing(liveCodingSettings.missingParticipantGrace)
        missing.forEach { (interviewId, personId) ->
            editorSessionService.notifyParticipantMissing(interviewId, personId)

            runCatching {
                val interview = interviewRepository.findById(interviewId) ?: return@runCatching
                val person = personRepository.findById(personId) ?: return@runCatching
                emailService.sendMissingParticipantReminder(person.email, interviewId.value, interview.scheduledStart)
            }.onFailure { log.warn("Failed to remind participant {} of interview {}: {}", personId, interviewId, it.message) }
        }
    }

    fun expireRecordings() {
        interviewRepository.expireRecordings(liveCodingSettings.retention).forEach { expired ->
            val s3key = expired.videoS3key ?: return@forEach
            runCatching { interviewRecordingStorage.delete(s3key) }
                .onFailure { log.warn("Failed to delete recording {} of interview {}: {}", s3key, expired.interviewId, it.message) }
        }
    }

    fun notifyEndingSessions() {
        editorSessionService.notifyEndingSessions(liveCodingSettings.endingNotice)
    }

    fun closeIdleConnections() {
        editorSessionService.closeIdleConnections()
    }
}
