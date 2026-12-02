package ru.ifmo.se.livecoding.domain.vacancy

import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException

class VacancyNotFoundException(
    message: String = "Vacancy not found.",
) : DomainNotFoundException(message)
