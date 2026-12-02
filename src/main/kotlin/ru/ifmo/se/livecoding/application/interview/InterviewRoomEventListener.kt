package ru.ifmo.se.livecoding.application.interview

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import org.springframework.transaction.event.TransactionPhase
import org.springframework.transaction.event.TransactionalEventListener
import ru.ifmo.se.livecoding.application.common.EmailService
import ru.ifmo.se.livecoding.application.editor.EditorSessionService
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.person.PersonRepository
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository

@Component
class InterviewRoomEventListener(
    private val interviewRoomService: InterviewRoomService,
    private val editorSessionService: EditorSessionService,
    private val mediaRoomGateway: MediaRoomGateway,
    private val interviewRepository: InterviewRepository,
    private val personRepository: PersonRepository,
    private val vacancyRepository: VacancyRepository,
    private val emailService: EmailService,
) {
    private val log = LoggerFactory.getLogger(InterviewRoomEventListener::class.java)

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun onRoomClosed(event: InterviewRoomClosedEvent) {
        runCatching { interviewRoomService.finalize(event.interviewId, event.reason) }
            .onFailure { log.error("Failed to finalize the room of interview {}, it will be retried", event.interviewId, it) }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    @Transactional(propagation = Propagation.NOT_SUPPORTED)
    fun onStatusChanged(event: InterviewStatusChangedEvent) {
        if (event.status != InterviewStatus.CANCELLED) {
            return
        }

        runCatching {
            val interview = interviewRepository.findById(event.interviewId) ?: return
            val candidate = personRepository.findById(interview.candidateId) ?: return
            val vacancy = vacancyRepository.findById(interview.vacancyId) ?: return
            emailService.sendInterviewCancellation(candidate.email, vacancy.title, interview.scheduledStart)
        }.onFailure { log.warn("Failed to email the cancellation of interview {}: {}", event.interviewId, it.message) }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onExtended(event: InterviewExtendedEvent) {
        editorSessionService.notifyExtended(
            interviewId = event.interviewId,
            endsAt = event.endsAt,
            minutes = event.minutes,
            remainingMinutes = event.remainingMinutes,
        )
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onParticipantInvited(event: InterviewParticipantInvitedEvent) {
        editorSessionService.notifyParticipantInvited(event.interviewId, event.person, event.role)
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    fun onParticipantRemoved(event: InterviewParticipantRemovedEvent) {
        editorSessionService.removeParticipant(event.interviewId, event.personId)
        runCatching { mediaRoomGateway.removeParticipant(event.interviewId, event.personId) }
            .onFailure { log.debug("Participant {} is not in the media room of interview {}", event.personId, event.interviewId) }
    }
}
