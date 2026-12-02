package ru.ifmo.se.livecoding.domain.recruitment

import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId

interface ApplicationRepository {
    fun findIdByCandidateIdAndVacancyId(
        candidateId: PersonId,
        vacancyId: VacancyId,
    ): ApplicationId?
}
