package ru.ifmo.se.livecoding.domain.vacancy

import ru.ifmo.se.livecoding.domain.organization.TeamId

data class Vacancy(
    val id: VacancyId,
    val title: String,
    val teamId: TeamId,
    val status: VacancyStatus,
)
