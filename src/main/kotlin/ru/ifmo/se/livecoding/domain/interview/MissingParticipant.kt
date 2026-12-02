package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.person.PersonId

data class MissingParticipant(
    val interviewId: InterviewId,
    val personId: PersonId,
)
