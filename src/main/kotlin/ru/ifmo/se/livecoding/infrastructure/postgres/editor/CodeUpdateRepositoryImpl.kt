package ru.ifmo.se.livecoding.infrastructure.postgres.editor

import jakarta.persistence.EntityManager
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.domain.editor.CodeUpdate
import ru.ifmo.se.livecoding.domain.editor.CodeUpdateRepository
import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.interview.InterviewId

@Repository
class CodeUpdateRepositoryImpl(
    private val repo: JpaCodeUpdateRepository,
    private val mapper: CodeUpdateEntityMapper,
    private val entityManager: EntityManager,
) : CodeUpdateRepository {
    @Transactional
    override fun append(update: CodeUpdate) {
        entityManager.persist(mapper.toEntity(update))
        entityManager.flush()
    }

    override fun findAll(interviewId: InterviewId): List<CodeUpdate> =
        repo.findByIdInterviewIdOrderByIdRevision(interviewId.value).map(mapper::toDomain)

    override fun findAfter(
        interviewId: InterviewId,
        revision: Int,
    ): List<CodeUpdate> =
        repo
            .findByIdInterviewIdAndIdRevisionGreaterThanOrderByIdRevision(interviewId.value, revision)
            .map(mapper::toDomain)

    override fun findByOpId(
        interviewId: InterviewId,
        opId: OperationId,
    ): CodeUpdate? = repo.findByIdInterviewIdAndOpId(interviewId.value, opId.value)?.let(mapper::toDomain)
}
