package ru.ifmo.se.livecoding.infrastructure.postgres.editor

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaCodeUpdateRepository : JpaRepository<CodeUpdateEntity, CodeUpdateKey> {
    fun findByIdInterviewIdOrderByIdRevision(interviewId: UUID): List<CodeUpdateEntity>

    fun findByIdInterviewIdAndIdRevisionGreaterThanOrderByIdRevision(
        interviewId: UUID,
        revision: Int,
    ): List<CodeUpdateEntity>

    fun findByIdInterviewIdAndOpId(
        interviewId: UUID,
        opId: UUID,
    ): CodeUpdateEntity?
}
