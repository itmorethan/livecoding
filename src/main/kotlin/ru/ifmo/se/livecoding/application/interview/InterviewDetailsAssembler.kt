package ru.ifmo.se.livecoding.application.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewFeedbackRepository
import ru.ifmo.se.livecoding.domain.person.PersonNotFoundException
import ru.ifmo.se.livecoding.domain.person.PersonRepository
import ru.ifmo.se.livecoding.domain.recruitment.ApplicationRepository
import ru.ifmo.se.livecoding.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository

@Component
class InterviewDetailsAssembler(
    private val personRepository: PersonRepository,
    private val vacancyRepository: VacancyRepository,
    private val applicationRepository: ApplicationRepository,
    private val interviewFeedbackRepository: InterviewFeedbackRepository,
) {
    fun assemble(interview: Interview): InterviewDetails {
        val candidate =
            personRepository.findById(interview.candidateId)
                ?: throw PersonNotFoundException()
        val teamlead =
            personRepository.findById(interview.teamleadId)
                ?: throw PersonNotFoundException()
        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()

        return InterviewDetails(
            interview = interview,
            applicationId =
                applicationRepository.findIdByCandidateIdAndVacancyId(
                    candidateId = interview.candidateId,
                    vacancyId = interview.vacancyId,
                ),
            candidate = candidate,
            teamlead = teamlead,
            vacancy = vacancy,
            feedback = interviewFeedbackRepository.findByInterviewId(interview.id),
        )
    }
}
