package ru.ifmo.se.livecoding.presentation.interview

import ru.ifmo.se.livecoding.domain.interview.InterviewDecision
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.vacancy.VacancyStatus
import ru.ifmo.se.livecoding.presentation.common.PersonSummaryResponse
import java.time.Instant
import java.util.UUID

data class InterviewResponse(
    val id: UUID,
    val applicationId: UUID?,
    val candidate: PersonSummaryResponse,
    val teamlead: PersonSummaryResponse,
    val vacancy: VacancySummaryResponse,
    val scheduledStart: Instant,
    val scheduledEnd: Instant,
    val extendedMinutes: Int,
    val status: InterviewStatus,
    val languageId: UUID?,
    val startedAt: Instant?,
    val endedAt: Instant?,
    val recordingStatus: RecordingStatus,
    val feedback: InterviewFeedbackResponse?,
)

data class VacancySummaryResponse(
    val id: UUID,
    val title: String,
    val status: VacancyStatus,
)

data class InterviewFeedbackResponse(
    val id: UUID,
    val review: String,
    val score: Int,
    val decision: InterviewDecision,
)

data class LiveSessionResponse(
    val interviewId: UUID,
    val role: ParticipantRole,
    val mediaServerUrl: String,
    val mediaToken: String,
    val editorWebsocketUrl: String,
    val endsAt: Instant,
    val extension: ExtensionLimitsResponse?,
)

data class ExtensionLimitsResponse(
    val minMinutes: Int,
    val remainingMinutes: Int,
)

data class InterviewParticipantResponse(
    val person: PersonSummaryResponse,
    val role: ParticipantRole,
    val firstJoinedAt: Instant?,
    val lastLeftAt: Instant?,
)

data class InterviewCodeResponse(
    val interviewId: UUID,
    val languageId: UUID?,
    val code: String,
)
