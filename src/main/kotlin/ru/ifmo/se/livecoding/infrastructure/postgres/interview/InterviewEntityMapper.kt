package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId

@Component
class InterviewEntityMapper {
    fun toDomain(entity: InterviewEntity): Interview =
        Interview(
            id = InterviewId(entity.id),
            candidateId = PersonId(entity.candidateId),
            teamleadId = PersonId(entity.teamleadId),
            vacancyId = VacancyId(entity.vacancyId),
            scheduledStart = entity.scheduledStart,
            scheduledEnd = entity.scheduledEnd,
            status = entity.status,
            extendedMinutes = entity.extendedMinutes.toInt(),
            languageId = entity.languageId?.let(::LanguageId),
            startedAt = entity.startedAt,
            endedAt = entity.endedAt,
            recordingStatus = entity.recordingStatus,
            egressId = entity.egressId,
            videoS3key = entity.videoS3key,
            finalCode = entity.finalCode,
        )
}
