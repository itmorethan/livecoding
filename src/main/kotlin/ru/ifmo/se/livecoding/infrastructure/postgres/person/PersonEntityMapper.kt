package ru.ifmo.se.livecoding.infrastructure.postgres.person

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.organization.CompanyId
import ru.ifmo.se.livecoding.domain.organization.TeamId
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId

@Component
class PersonEntityMapper {
    fun toDomain(entity: PersonEntity): Person =
        Person(
            id = PersonId(entity.id),
            name = entity.name,
            email = entity.email,
            role = entity.role,
            companyId = entity.companyId?.let(::CompanyId),
            teamId = entity.teamId?.let(::TeamId),
        )
}
