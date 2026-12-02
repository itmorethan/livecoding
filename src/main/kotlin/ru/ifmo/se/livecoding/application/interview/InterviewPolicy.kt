package ru.ifmo.se.livecoding.application.interview

import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipant
import ru.ifmo.se.livecoding.domain.organization.Team
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonRole
import ru.ifmo.se.livecoding.domain.vacancy.Vacancy

@Component
class InterviewPolicy {
    fun checkCanConnect(
        caller: Person,
        participant: InterviewParticipant?,
    ) {
        if (participant != null && participant.personId == caller.id) {
            return
        }

        throw AccessDeniedException("Access is denied. Only the participants of the interview may connect.")
    }

    fun checkCanManage(
        caller: Person,
        interview: Interview,
    ) {
        if (caller.role == PersonRole.TEAM_LEAD && interview.teamleadId == caller.id) {
            return
        }

        throw AccessDeniedException("Access is denied. Only the team lead who conducts the interview may manage it.")
    }

    fun checkCanViewParticipants(
        caller: Person,
        participants: List<InterviewParticipant>,
        team: Team,
    ) {
        if (caller.role == PersonRole.ADMIN) {
            return
        }

        if (participants.any { it.personId == caller.id }) {
            return
        }

        val companyId = caller.companyId
        if (caller.role == PersonRole.HR && companyId != null && team.companyId == companyId) {
            return
        }

        throw AccessDeniedException("Access is denied. Only the participants and HR of the company may view the participants.")
    }

    fun checkCanViewResults(
        caller: Person,
        interview: Interview,
        vacancy: Vacancy,
        team: Team,
    ) {
        if (caller.role == PersonRole.ADMIN) {
            return
        }

        val companyId = caller.companyId
        if (caller.role == PersonRole.HR && companyId != null && team.companyId == companyId) {
            return
        }

        val teamId = caller.teamId
        if (caller.role == PersonRole.TEAM_LEAD &&
            (interview.teamleadId == caller.id || (teamId != null && vacancy.teamId == teamId))
        ) {
            return
        }

        throw AccessDeniedException("Access is denied.")
    }

    fun canInvite(
        person: Person,
        team: Team,
    ): Boolean = person.role in INVITABLE_ROLES && person.companyId == team.companyId

    private companion object {
        private val INVITABLE_ROLES =
            setOf(
                PersonRole.TEAM_LEAD,
                PersonRole.DEVELOPER,
                PersonRole.MANAGER,
                PersonRole.HR,
            )
    }
}
