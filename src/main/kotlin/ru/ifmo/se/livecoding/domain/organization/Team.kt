package ru.ifmo.se.livecoding.domain.organization

import ru.ifmo.se.livecoding.domain.person.PersonId

data class Team(
    val id: TeamId,
    val name: String,
    val companyId: CompanyId,
    val teamleadId: PersonId,
)
