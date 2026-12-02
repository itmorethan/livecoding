package ru.ifmo.se.livecoding.application.interview

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import ru.ifmo.se.livecoding.application.editor.EditorSessionService
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Clock

@Service
class InterviewRecordingService(
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val mediaRoomGateway: MediaRoomGateway,
    private val recordingGateway: RecordingGateway,
    private val editorSessionService: EditorSessionService,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(InterviewRecordingService::class.java)

    fun onParticipantJoined(
        interviewId: InterviewId,
        personId: PersonId,
    ) {
        interviewParticipantRepository.markJoined(interviewId, personId, clock.instant())

        val interview = interviewRepository.findById(interviewId) ?: return
        if (personId != interview.candidateId && personId != interview.teamleadId) {
            return
        }
        if (interview.status != InterviewStatus.SCHEDULED ||
            interview.endedAt != null ||
            interview.recordingStatus != RecordingStatus.NONE
        ) {
            return
        }

        val present = mediaRoomGateway.listParticipantIds(interviewId)
        if (interview.candidateId !in present || interview.teamleadId !in present) {
            return
        }

        if (!interviewRepository.tryStartRecording(interviewId, clock.instant())) {
            return
        }
        editorSessionService.notifyRecordingStatus(interviewId, RecordingStatus.STARTING)

        val egressId =
            runCatching { recordingGateway.start(interview) }
                .getOrElse {
                    log.error("Failed to start the recording of interview {}", interviewId, it)
                    interviewRepository.cancelRecordingStart(interviewId)
                    editorSessionService.notifyRecordingStatus(interviewId, RecordingStatus.NONE)
                    return
                }

        val status = interviewRepository.attachEgress(interviewId, egressId)
        if (status == RecordingStatus.RECORDING) {
            editorSessionService.notifyRecordingStatus(interviewId, status)
            return
        }

        runCatching { recordingGateway.stop(egressId) }
            .onFailure { log.warn("Failed to stop recording {} of the closed interview {}: {}", egressId, interviewId, it.message) }
    }

    fun onParticipantLeft(
        interviewId: InterviewId,
        personId: PersonId,
    ) {
        interviewParticipantRepository.markLeft(interviewId, personId, clock.instant())
    }

    fun onRecordingEnded(
        interviewId: InterviewId,
        egressId: String,
        videoS3key: String?,
    ) {
        if (videoS3key != null && interviewRepository.completeRecording(egressId, videoS3key)) {
            editorSessionService.notifyRecordingStatus(interviewId, RecordingStatus.AVAILABLE)
            return
        }

        if (interviewRepository.failRecording(egressId)) {
            editorSessionService.notifyRecordingStatus(interviewId, RecordingStatus.FAILED)
        }
    }
}
