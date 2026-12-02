package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RoomCloseReason
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant

data class InterviewRoomClosedEvent(
    val interviewId: InterviewId,
    val reason: RoomCloseReason,
)

data class InterviewStatusChangedEvent(
    val interviewId: InterviewId,
    val status: InterviewStatus,
)

data class InterviewExtendedEvent(
    val interviewId: InterviewId,
    val endsAt: Instant,
    val minutes: Int,
    val remainingMinutes: Int,
)

data class InterviewParticipantInvitedEvent(
    val interviewId: InterviewId,
    val person: Person,
    val role: ParticipantRole,
)

data class InterviewParticipantRemovedEvent(
    val interviewId: InterviewId,
    val personId: PersonId,
)
