package ru.ifmo.se.livecoding.infrastructure.postgres.organization

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.organization.CompanyId
import ru.ifmo.se.livecoding.domain.organization.Team
import ru.ifmo.se.livecoding.domain.organization.TeamId
import ru.ifmo.se.livecoding.domain.organization.TeamRepository
import ru.ifmo.se.livecoding.domain.person.PersonId

@Repository
class TeamRepositoryImpl(
    private val repo: JpaTeamRepository,
) : TeamRepository {
    override fun findById(id: TeamId): Team? =
        repo
            .findById(id.value)
            .map {
                Team(
                    id = TeamId(it.id),
                    name = it.name,
                    companyId = CompanyId(it.companyId),
                    teamleadId = PersonId(it.teamleadId),
                )
            }.orElse(null)
}
