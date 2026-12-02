package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewFeedback
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipant
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.recruitment.ApplicationId
import ru.ifmo.se.livecoding.domain.vacancy.Vacancy
import java.time.Instant

data class InterviewDetails(
    val interview: Interview,
    val applicationId: ApplicationId?,
    val candidate: Person,
    val teamlead: Person,
    val vacancy: Vacancy,
    val feedback: InterviewFeedback? = null,
)

data class InterviewParticipantDetails(
    val participant: InterviewParticipant,
    val person: Person,
)

data class ExtensionLimits(
    val minMinutes: Int,
    val remainingMinutes: Int,
)

data class LiveSessionDetails(
    val interviewId: InterviewId,
    val role: ParticipantRole,
    val mediaServerUrl: String,
    val mediaToken: String,
    val editorWebsocketUrl: String,
    val endsAt: Instant,
    val extension: ExtensionLimits?,
)

data class InterviewCodeDetails(
    val interviewId: InterviewId,
    val languageId: LanguageId?,
    val code: String,
)
