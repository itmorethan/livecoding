package ru.ifmo.se.livecoding.application.editor

import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Service
import ru.ifmo.se.livecoding.application.interview.LiveCodingSettings
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomClosedException
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomNotOpenException
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import java.time.Clock

@Service
class EditorAccessService(
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val liveCodingSettings: LiveCodingSettings,
    private val clock: Clock,
) {
    fun checkCanConnect(
        interviewId: InterviewId,
        principal: EditorPrincipal,
    ) {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        when (principal) {
            is EditorPrincipal.Participant -> {
                interviewParticipantRepository.find(interviewId, principal.personId)
                    ?: throw AccessDeniedException("Access is denied. Only the participants of the interview may connect.")
            }

            is EditorPrincipal.Recorder -> {
                if (principal.interviewId != interviewId) {
                    throw AccessDeniedException("Access is denied. The recorder token belongs to another interview.")
                }
            }
        }

        val now = clock.instant()
        if (interview.status != InterviewStatus.SCHEDULED || interview.endedAt != null || !now.isBefore(interview.scheduledEnd)) {
            throw InterviewRoomClosedException()
        }

        val opensAt = interview.scheduledStart.minus(liveCodingSettings.roomOpensBefore)
        if (now.isBefore(opensAt)) {
            throw InterviewRoomNotOpenException(opensAt)
        }
    }
}
