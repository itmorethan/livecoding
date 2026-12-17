package ru.ifmo.se.livecoding.application.interview

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.application.common.EventBus
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewBadRequestException
import ru.ifmo.se.livecoding.domain.interview.InterviewCancelledEvent
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewNotScheduledException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomClosedException
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomNotOpenException
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RoomCloseReason
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository
import java.time.Clock
import java.time.Instant

@Service
class InterviewSessionService(
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val vacancyRepository: VacancyRepository,
    private val interviewPolicy: InterviewPolicy,
    private val interviewDetailsAssembler: InterviewDetailsAssembler,
    private val mediaRoomGateway: MediaRoomGateway,
    private val liveCodingSettings: LiveCodingSettings,
    private val eventPublisher: ApplicationEventPublisher,
    private val eventBus: EventBus,
    private val clock: Clock,
) {
    fun connect(
        caller: Person,
        interviewId: InterviewId,
    ): LiveSessionDetails {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        val participant = interviewParticipantRepository.find(interviewId, caller.id)
        interviewPolicy.checkCanConnect(caller, participant)
        checkNotNull(participant)

        checkRoomOpen(interview, clock.instant())

        return LiveSessionDetails(
            interviewId = interview.id,
            role = participant.role,
            mediaServerUrl = liveCodingSettings.mediaServerUrl,
            mediaToken = mediaRoomGateway.issueToken(interview.id, caller, participant.role),
            editorWebsocketUrl = liveCodingSettings.editorWebsocketUrl(interview.id.toString()),
            endsAt = interview.scheduledEnd,
            extension =
                if (participant.role == ParticipantRole.INTERVIEWER) {
                    extensionLimits(interview)
                } else {
                    null
                },
        )
    }

    @Transactional
    fun extend(
        caller: Person,
        command: ExtendInterviewCommand,
    ): InterviewDetails {
        val interview =
            interviewRepository.findById(command.interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanManage(caller, interview)

        if (command.minutes < liveCodingSettings.extensionMinMinutes) {
            throw InterviewBadRequestException(
                "The interview is extended by at least ${liveCodingSettings.extensionMinMinutes} minutes.",
            )
        }

        interviewRepository.extend(
            id = interview.id,
            teamleadId = caller.id,
            minutes = command.minutes,
            minMinutes = liveCodingSettings.extensionMinMinutes,
            maxTotalMinutes = liveCodingSettings.extensionMaxTotalMinutes,
        )

        val extended =
            interviewRepository.findById(interview.id)
                ?: throw InterviewNotFoundException()

        eventPublisher.publishEvent(
            InterviewExtendedEvent(
                interviewId = extended.id,
                endsAt = extended.scheduledEnd,
                minutes = command.minutes,
                remainingMinutes = extensionLimits(extended).remainingMinutes,
            ),
        )

        return interviewDetailsAssembler.assemble(extended)
    }

    @Transactional
    fun updateStatus(
        caller: Person,
        command: UpdateInterviewStatusCommand,
    ): InterviewDetails {
        val interview =
            interviewRepository.findById(command.interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanManage(caller, interview)

        if (command.status == InterviewStatus.SCHEDULED) {
            throw InterviewBadRequestException("Status must be COMPLETED or CANCELLED.")
        }

        if (interview.status != InterviewStatus.SCHEDULED) {
            throw InterviewNotScheduledException()
        }

        val finished = interviewRepository.finish(interview.id, command.status, clock.instant())
        if (!finished) {
            throw InterviewNotScheduledException()
        }

        if (interview.endedAt == null) {
            eventPublisher.publishEvent(
                InterviewRoomClosedEvent(
                    interviewId = interview.id,
                    reason = RoomCloseReason.of(command.status),
                ),
            )
        }
        eventPublisher.publishEvent(InterviewStatusChangedEvent(interview.id, command.status))

        if (command.status == InterviewStatus.CANCELLED) {
            val participantIds =
                interviewParticipantRepository
                    .findByInterviewId(interview.id)
                    .filter { it.role == ParticipantRole.MEMBER }
                    .map { it.personId }
                    .toSet()
            val vacancyTitle = vacancyRepository.findById(interview.vacancyId)?.title ?: ""
            eventBus.publish(
                InterviewCancelledEvent(
                    interviewId = interview.id,
                    candidateId = interview.candidateId,
                    teamleadId = interview.teamleadId,
                    participantIds = participantIds,
                    vacancyTitle = vacancyTitle,
                    actorId = caller.id,
                ),
            )
        }

        val updated =
            interviewRepository.findById(interview.id)
                ?: throw InterviewNotFoundException()
        return interviewDetailsAssembler.assemble(updated)
    }

    private fun checkRoomOpen(
        interview: Interview,
        now: Instant,
    ) {
        if (interview.status != InterviewStatus.SCHEDULED || interview.endedAt != null || !now.isBefore(interview.scheduledEnd)) {
            throw InterviewRoomClosedException()
        }

        val opensAt = interview.scheduledStart.minus(liveCodingSettings.roomOpensBefore)
        if (now.isBefore(opensAt)) {
            throw InterviewRoomNotOpenException(opensAt)
        }
    }

    private fun extensionLimits(interview: Interview): ExtensionLimits =
        ExtensionLimits(
            minMinutes = liveCodingSettings.extensionMinMinutes,
            remainingMinutes = (liveCodingSettings.extensionMaxTotalMinutes - interview.extendedMinutes).coerceAtLeast(0),
        )
}
