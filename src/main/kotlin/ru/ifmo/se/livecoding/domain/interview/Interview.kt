package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.vacancy.VacancyId
import java.time.Instant

data class Interview(
    val id: InterviewId,
    val candidateId: PersonId,
    val teamleadId: PersonId,
    val vacancyId: VacancyId,
    val scheduledStart: Instant,
    val scheduledEnd: Instant,
    val status: InterviewStatus,
    val extendedMinutes: Int,
    val languageId: LanguageId?,
    val startedAt: Instant?,
    val endedAt: Instant?,
    val recordingStatus: RecordingStatus,
    val egressId: String?,
    val videoS3key: String?,
    val finalCode: String?,
)
