package ru.ifmo.se.livecoding.domain.editor

import ru.ifmo.se.livecoding.domain.interview.InterviewId

interface CodeUpdateRepository {
    fun append(update: CodeUpdate)

    fun findAll(interviewId: InterviewId): List<CodeUpdate>

    fun findAfter(
        interviewId: InterviewId,
        revision: Int,
    ): List<CodeUpdate>

    fun findByOpId(
        interviewId: InterviewId,
        opId: OperationId,
    ): CodeUpdate?
}
