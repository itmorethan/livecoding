package ru.ifmo.se.livecoding.application.interview

import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.application.editor.EditorSessionService
import ru.ifmo.se.livecoding.domain.editor.CodeUpdateRepository
import ru.ifmo.se.livecoding.domain.editor.EditorDocument
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.RoomCloseReason
import java.time.Clock
import java.time.Duration

@Service
class InterviewRoomService(
    private val interviewRepository: InterviewRepository,
    private val codeUpdateRepository: CodeUpdateRepository,
    private val editorSessionService: EditorSessionService,
    private val mediaRoomGateway: MediaRoomGateway,
    private val recordingGateway: RecordingGateway,
    private val eventPublisher: ApplicationEventPublisher,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(InterviewRoomService::class.java)

    fun findRoomsToClose(): List<Interview> = interviewRepository.findRoomsToClose(clock.instant())

    fun findRoomsToFinalize(): List<Interview> = interviewRepository.findClosedRoomsWithoutCode(clock.instant().minus(FINALIZATION_DELAY))

    @Transactional
    fun closeByTime(interview: Interview) {
        val closed = interviewRepository.closeRoom(interview.id, clock.instant())
        if (closed) {
            eventPublisher.publishEvent(InterviewRoomClosedEvent(interview.id, RoomCloseReason.TIME_IS_OVER))
        }
    }

    fun finalize(
        interviewId: InterviewId,
        reason: RoomCloseReason,
    ) {
        val text =
            editorSessionService.closeRoom(interviewId, reason)
                ?: EditorDocument.replay(codeUpdateRepository.findAll(interviewId)).text
        interviewRepository.saveFinalCode(interviewId, text)

        val interview = interviewRepository.findById(interviewId) ?: return
        interview.egressId?.let { egressId ->
            runCatching { recordingGateway.stop(egressId) }
                .onFailure { log.warn("Failed to stop recording {} of interview {}: {}", egressId, interviewId, it.message) }
        }
        runCatching { mediaRoomGateway.deleteRoom(interviewId) }
            .onFailure { log.warn("Failed to delete media room of interview {}: {}", interviewId, it.message) }
    }

    private companion object {
        private val FINALIZATION_DELAY = Duration.ofMinutes(1)
    }
}
