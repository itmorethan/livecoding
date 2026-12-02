package ru.ifmo.se.livecoding.presentation.interview

import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.livecoding.application.interview.InterviewParticipantService
import ru.ifmo.se.livecoding.application.interview.InviteParticipantCommand
import ru.ifmo.se.livecoding.application.interview.RemoveParticipantCommand
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.person.PersonRole
import ru.ifmo.se.livecoding.infrastructure.security.annotation.RequiresRole
import java.util.UUID

@RestController
@RequestMapping("/api/interviews/{interviewId}/participants")
class InterviewParticipantController(
    private val interviewParticipantService: InterviewParticipantService,
    private val interviewResponseMapper: InterviewResponseMapper,
) {
    @GetMapping
    @RequiresRole(
        PersonRole.CANDIDATE,
        PersonRole.HR,
        PersonRole.TEAM_LEAD,
        PersonRole.DEVELOPER,
        PersonRole.MANAGER,
        PersonRole.ADMIN,
    )
    fun getParticipants(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
    ): ResponseEntity<List<InterviewParticipantResponse>> {
        val participants = interviewParticipantService.getParticipants(currentPerson, InterviewId(interviewId))
        return ResponseEntity.ok(participants.map(interviewResponseMapper::toResponse))
    }

    @PutMapping("/{personId}")
    @RequiresRole(PersonRole.TEAM_LEAD)
    fun invite(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
        @PathVariable personId: UUID,
    ): ResponseEntity<InterviewParticipantResponse> {
        val participant =
            interviewParticipantService.invite(
                currentPerson,
                InviteParticipantCommand(
                    interviewId = InterviewId(interviewId),
                    personId = PersonId(personId),
                ),
            )
        return ResponseEntity.ok(interviewResponseMapper.toResponse(participant))
    }

    @DeleteMapping("/{personId}")
    @RequiresRole(PersonRole.TEAM_LEAD)
    fun remove(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
        @PathVariable personId: UUID,
    ): ResponseEntity<Void> {
        interviewParticipantService.remove(
            currentPerson,
            RemoveParticipantCommand(
                interviewId = InterviewId(interviewId),
                personId = PersonId(personId),
            ),
        )
        return ResponseEntity.noContent().build()
    }
}
