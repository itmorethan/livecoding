package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.person.PersonId

data class ExtendInterviewCommand(
    val interviewId: InterviewId,
    val minutes: Int,
)

data class UpdateInterviewStatusCommand(
    val interviewId: InterviewId,
    val status: InterviewStatus,
)

data class InviteParticipantCommand(
    val interviewId: InterviewId,
    val personId: PersonId,
)

data class RemoveParticipantCommand(
    val interviewId: InterviewId,
    val personId: PersonId,
)
