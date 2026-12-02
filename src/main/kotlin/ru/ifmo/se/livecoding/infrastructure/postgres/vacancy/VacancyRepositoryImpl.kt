package ru.ifmo.se.livecoding.infrastructure.postgres.vacancy

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.organization.TeamId
import ru.ifmo.se.livecoding.domain.vacancy.Vacancy
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository

@Repository
class VacancyRepositoryImpl(
    private val repo: JpaVacancyRepository,
) : VacancyRepository {
    override fun findById(id: VacancyId): Vacancy? =
        repo
            .findById(id.value)
            .map {
                Vacancy(
                    id = VacancyId(it.id),
                    title = it.title,
                    teamId = TeamId(it.teamId),
                    status = it.status,
                )
            }.orElse(null)
}
