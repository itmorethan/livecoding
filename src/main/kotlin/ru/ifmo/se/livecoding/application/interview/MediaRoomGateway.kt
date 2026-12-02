package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId

interface MediaRoomGateway {
    fun issueToken(
        interviewId: InterviewId,
        person: Person,
        role: ParticipantRole,
    ): String

    fun listParticipantIds(interviewId: InterviewId): Set<PersonId>

    fun removeParticipant(
        interviewId: InterviewId,
        personId: PersonId,
    )

    fun deleteRoom(interviewId: InterviewId)
}
