package ru.ifmo.se.livecoding.domain.vacancy

interface VacancyRepository {
    fun findById(id: VacancyId): Vacancy?
}
