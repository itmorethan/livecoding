package ru.ifmo.se.livecoding.presentation.interview

import jakarta.validation.Valid
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.livecoding.application.interview.ExtendInterviewCommand
import ru.ifmo.se.livecoding.application.interview.InterviewResultService
import ru.ifmo.se.livecoding.application.interview.InterviewSessionService
import ru.ifmo.se.livecoding.application.interview.UpdateInterviewStatusCommand
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonRole
import ru.ifmo.se.livecoding.infrastructure.security.annotation.RequiresRole
import java.net.URI
import java.util.UUID

@Validated
@RestController
@RequestMapping("/api/interviews/{interviewId}")
class InterviewSessionController(
    private val interviewSessionService: InterviewSessionService,
    private val interviewResultService: InterviewResultService,
    private val interviewResponseMapper: InterviewResponseMapper,
) {
    @PostMapping("/connections")
    @RequiresRole(
        PersonRole.CANDIDATE,
        PersonRole.HR,
        PersonRole.TEAM_LEAD,
        PersonRole.DEVELOPER,
        PersonRole.MANAGER,
    )
    fun connect(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
    ): ResponseEntity<LiveSessionResponse> {
        val session = interviewSessionService.connect(currentPerson, InterviewId(interviewId))
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewResponseMapper.toResponse(session))
    }

    @PostMapping("/extensions")
    @RequiresRole(PersonRole.TEAM_LEAD)
    fun extend(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
        @Valid @RequestBody request: InterviewExtensionRequest,
    ): ResponseEntity<InterviewResponse> {
        val details =
            interviewSessionService.extend(
                currentPerson,
                ExtendInterviewCommand(
                    interviewId = InterviewId(interviewId),
                    minutes = checkNotNull(request.minutes),
                ),
            )
        return ResponseEntity.status(HttpStatus.CREATED).body(interviewResponseMapper.toResponse(details))
    }

    @PutMapping("/status")
    @RequiresRole(PersonRole.TEAM_LEAD)
    fun updateStatus(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
        @Valid @RequestBody request: InterviewStatusRequest,
    ): ResponseEntity<InterviewResponse> {
        val details =
            interviewSessionService.updateStatus(
                currentPerson,
                UpdateInterviewStatusCommand(
                    interviewId = InterviewId(interviewId),
                    status = checkNotNull(request.status),
                ),
            )
        return ResponseEntity.ok(interviewResponseMapper.toResponse(details))
    }

    @GetMapping("/recording")
    @RequiresRole(PersonRole.HR, PersonRole.TEAM_LEAD, PersonRole.ADMIN)
    fun getRecording(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
    ): ResponseEntity<Void> {
        val url = interviewResultService.getRecordingUrl(currentPerson, InterviewId(interviewId))
        return ResponseEntity
            .status(HttpStatus.FOUND)
            .header(HttpHeaders.LOCATION, URI.create(url).toString())
            .build()
    }

    @GetMapping("/code")
    @RequiresRole(PersonRole.HR, PersonRole.TEAM_LEAD, PersonRole.ADMIN)
    fun getCode(
        @AuthenticationPrincipal currentPerson: Person,
        @PathVariable interviewId: UUID,
    ): ResponseEntity<InterviewCodeResponse> {
        val code = interviewResultService.getCode(currentPerson, InterviewId(interviewId))
        return ResponseEntity.ok(interviewResponseMapper.toResponse(code))
    }
}
