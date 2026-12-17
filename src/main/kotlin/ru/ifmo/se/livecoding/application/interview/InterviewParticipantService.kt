package ru.ifmo.se.livecoding.application.interview

import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.application.common.EventBus
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipant
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantConflictException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomClosedException
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.organization.Team
import ru.ifmo.se.livecoding.domain.organization.TeamNotFoundException
import ru.ifmo.se.livecoding.domain.organization.TeamRepository
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonNotFoundException
import ru.ifmo.se.livecoding.domain.person.PersonRepository
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId
import ru.ifmo.se.livecoding.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantInvitedEvent as ParticipantInvitedDomainEvent
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRemovedEvent as ParticipantRemovedDomainEvent

@Service
class InterviewParticipantService(
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val personRepository: PersonRepository,
    private val vacancyRepository: VacancyRepository,
    private val teamRepository: TeamRepository,
    private val interviewPolicy: InterviewPolicy,
    private val eventPublisher: ApplicationEventPublisher,
    private val eventBus: EventBus,
) {
    fun getParticipants(
        caller: Person,
        interviewId: InterviewId,
    ): List<InterviewParticipantDetails> {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()
        val participants = interviewParticipantRepository.findByInterviewId(interview.id)

        interviewPolicy.checkCanViewParticipants(caller, participants, findTeam(interview.vacancyId))

        val persons = personRepository.findAllByIds(participants.map { it.personId }).associateBy { it.id }
        return participants
            .sortedBy { it.role.ordinal }
            .mapNotNull { participant ->
                persons[participant.personId]?.let { InterviewParticipantDetails(participant, it) }
            }
    }

    @Transactional
    fun invite(
        caller: Person,
        command: InviteParticipantCommand,
    ): InterviewParticipantDetails {
        val interview =
            interviewRepository.findById(command.interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanManage(caller, interview)

        val person =
            personRepository.findById(command.personId)
                ?: throw PersonNotFoundException()

        interviewParticipantRepository.find(interview.id, person.id)?.let {
            return InterviewParticipantDetails(it, person)
        }

        if (interview.status != InterviewStatus.SCHEDULED || interview.endedAt != null) {
            throw InterviewRoomClosedException()
        }

        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()
        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        if (!interviewPolicy.canInvite(person, team)) {
            throw InterviewParticipantConflictException(
                "Only a team lead, a developer, a manager or HR of the company of the vacancy may be invited.",
            )
        }

        val participant =
            interviewParticipantRepository.add(
                InterviewParticipant(
                    interviewId = interview.id,
                    personId = person.id,
                    role = ParticipantRole.MEMBER,
                ),
            )

        eventPublisher.publishEvent(InterviewParticipantInvitedEvent(interview.id, person, participant.role))
        eventBus.publish(
            ParticipantInvitedDomainEvent(
                interviewId = interview.id,
                participantId = person.id,
                vacancyTitle = vacancy.title,
                scheduledStart = interview.scheduledStart,
                actorId = caller.id,
            ),
        )
        return InterviewParticipantDetails(participant, person)
    }

    @Transactional
    fun remove(
        caller: Person,
        command: RemoveParticipantCommand,
    ) {
        val interview =
            interviewRepository.findById(command.interviewId)
                ?: throw InterviewNotFoundException()

        interviewPolicy.checkCanManage(caller, interview)

        val participant =
            interviewParticipantRepository.find(interview.id, command.personId)
                ?: throw InterviewParticipantNotFoundException()

        if (participant.role != ParticipantRole.MEMBER) {
            throw InterviewParticipantConflictException("The candidate and the team lead can not be removed.")
        }

        interviewParticipantRepository.delete(interview.id, participant.personId)
        eventPublisher.publishEvent(InterviewParticipantRemovedEvent(interview.id, participant.personId))
        val vacancyTitle = vacancyRepository.findById(interview.vacancyId)?.title ?: ""
        eventBus.publish(
            ParticipantRemovedDomainEvent(
                interviewId = interview.id,
                participantId = participant.personId,
                vacancyTitle = vacancyTitle,
                actorId = caller.id,
            ),
        )
    }

    private fun findTeam(vacancyId: VacancyId): Team {
        val vacancy =
            vacancyRepository.findById(vacancyId)
                ?: throw VacancyNotFoundException()
        return teamRepository.findById(vacancy.teamId)
            ?: throw TeamNotFoundException()
    }
}
