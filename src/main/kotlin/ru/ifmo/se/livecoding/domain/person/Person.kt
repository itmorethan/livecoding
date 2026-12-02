package ru.ifmo.se.livecoding.domain.person

import ru.ifmo.se.livecoding.domain.organization.CompanyId
import ru.ifmo.se.livecoding.domain.organization.TeamId

data class Person(
    val id: PersonId,
    val name: String,
    val email: String,
    val role: PersonRole,
    val companyId: CompanyId?,
    val teamId: TeamId?,
)
