package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.EntityManager
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipant
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.MissingParticipant
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Repository
class InterviewParticipantRepositoryImpl(
    private val repo: JpaInterviewParticipantRepository,
    private val entityManager: EntityManager,
) : InterviewParticipantRepository {
    override fun findByInterviewId(interviewId: InterviewId): List<InterviewParticipant> =
        repo.findByIdInterviewId(interviewId.value).map { it.toDomain() }

    override fun find(
        interviewId: InterviewId,
        personId: PersonId,
    ): InterviewParticipant? =
        repo
            .findById(InterviewParticipantKey(interviewId.value, personId.value))
            .map { it.toDomain() }
            .orElse(null)

    @Transactional
    override fun add(participant: InterviewParticipant): InterviewParticipant {
        val entity =
            InterviewParticipantEntity(
                id = InterviewParticipantKey(participant.interviewId.value, participant.personId.value),
                role = participant.role,
            )
        entityManager.persist(entity)
        entityManager.flush()
        return entity.toDomain()
    }

    @Transactional
    override fun delete(
        interviewId: InterviewId,
        personId: PersonId,
    ) {
        repo.deleteById(InterviewParticipantKey(interviewId.value, personId.value))
    }

    @Transactional
    override fun markJoined(
        interviewId: InterviewId,
        personId: PersonId,
        joinedAt: Instant,
    ) {
        repo.markJoined(interviewId.value, personId.value, joinedAt)
    }

    @Transactional
    override fun markLeft(
        interviewId: InterviewId,
        personId: PersonId,
        leftAt: Instant,
    ) {
        repo.markLeft(interviewId.value, personId.value, leftAt)
    }

    @Transactional
    override fun markMissing(grace: Duration): List<MissingParticipant> =
        repo.markMissing("${grace.toSeconds()} seconds").map { row ->
            MissingParticipant(
                interviewId = InterviewId(row[0] as UUID),
                personId = PersonId(row[1] as UUID),
            )
        }

    private fun InterviewParticipantEntity.toDomain(): InterviewParticipant =
        InterviewParticipant(
            interviewId = InterviewId(id.interviewId),
            personId = PersonId(id.personId),
            role = role,
            firstJoinedAt = firstJoinedAt,
            lastLeftAt = lastLeftAt,
        )
}
