package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Duration
import java.time.Instant

interface InterviewParticipantRepository {
    fun findByInterviewId(interviewId: InterviewId): List<InterviewParticipant>

    fun find(
        interviewId: InterviewId,
        personId: PersonId,
    ): InterviewParticipant?

    fun add(participant: InterviewParticipant): InterviewParticipant

    fun delete(
        interviewId: InterviewId,
        personId: PersonId,
    )

    fun markJoined(
        interviewId: InterviewId,
        personId: PersonId,
        joinedAt: Instant,
    )

    fun markLeft(
        interviewId: InterviewId,
        personId: PersonId,
        leftAt: Instant,
    )

    fun markMissing(grace: Duration): List<MissingParticipant>
}
