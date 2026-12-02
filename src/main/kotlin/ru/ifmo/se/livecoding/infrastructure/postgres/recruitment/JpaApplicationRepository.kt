package ru.ifmo.se.livecoding.infrastructure.postgres.recruitment

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaApplicationRepository : JpaRepository<ApplicationEntity, UUID> {
    fun findByCandidateIdAndVacancyId(
        candidateId: UUID,
        vacancyId: UUID,
    ): ApplicationEntity?
}
