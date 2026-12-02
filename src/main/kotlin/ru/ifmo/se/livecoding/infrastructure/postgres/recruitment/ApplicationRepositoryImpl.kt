package ru.ifmo.se.livecoding.infrastructure.postgres.recruitment

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.recruitment.ApplicationId
import ru.ifmo.se.livecoding.domain.recruitment.ApplicationRepository
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId

@Repository
class ApplicationRepositoryImpl(
    private val repo: JpaApplicationRepository,
) : ApplicationRepository {
    override fun findIdByCandidateIdAndVacancyId(
        candidateId: PersonId,
        vacancyId: VacancyId,
    ): ApplicationId? = repo.findByCandidateIdAndVacancyId(candidateId.value, vacancyId.value)?.let { ApplicationId(it.id) }
}
