package ru.ifmo.se.livecoding.domain.editor

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant

data class CodeUpdate(
    val interviewId: InterviewId,
    val revision: Int,
    val opId: OperationId,
    val authorId: PersonId?,
    val operation: TextOperation,
    val createdAt: Instant,
)
