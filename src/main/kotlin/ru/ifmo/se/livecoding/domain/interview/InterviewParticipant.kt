package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant

data class InterviewParticipant(
    val interviewId: InterviewId,
    val personId: PersonId,
    val role: ParticipantRole,
    val firstJoinedAt: Instant? = null,
    val lastLeftAt: Instant? = null,
)
