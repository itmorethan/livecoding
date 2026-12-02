package ru.ifmo.se.livecoding.presentation.interview

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.interview.InterviewCodeDetails
import ru.ifmo.se.livecoding.application.interview.InterviewDetails
import ru.ifmo.se.livecoding.application.interview.InterviewParticipantDetails
import ru.ifmo.se.livecoding.application.interview.LiveSessionDetails
import ru.ifmo.se.livecoding.presentation.common.toSummaryResponse

@Component
class InterviewResponseMapper {
    fun toResponse(details: InterviewDetails): InterviewResponse =
        InterviewResponse(
            id = details.interview.id.value,
            applicationId = details.applicationId?.value,
            candidate = details.candidate.toSummaryResponse(),
            teamlead = details.teamlead.toSummaryResponse(),
            vacancy =
                VacancySummaryResponse(
                    id = details.vacancy.id.value,
                    title = details.vacancy.title,
                    status = details.vacancy.status,
                ),
            scheduledStart = details.interview.scheduledStart,
            scheduledEnd = details.interview.scheduledEnd,
            extendedMinutes = details.interview.extendedMinutes,
            status = details.interview.status,
            languageId = details.interview.languageId?.value,
            startedAt = details.interview.startedAt,
            endedAt = details.interview.endedAt,
            recordingStatus = details.interview.recordingStatus,
            feedback =
                details.feedback?.let {
                    InterviewFeedbackResponse(
                        id = it.id.value,
                        review = it.review,
                        score = it.score.toInt(),
                        decision = it.decision,
                    )
                },
        )

    fun toResponse(details: LiveSessionDetails): LiveSessionResponse =
        LiveSessionResponse(
            interviewId = details.interviewId.value,
            role = details.role,
            mediaServerUrl = details.mediaServerUrl,
            mediaToken = details.mediaToken,
            editorWebsocketUrl = details.editorWebsocketUrl,
            endsAt = details.endsAt,
            extension = details.extension?.let { ExtensionLimitsResponse(it.minMinutes, it.remainingMinutes) },
        )

    fun toResponse(details: InterviewParticipantDetails): InterviewParticipantResponse =
        InterviewParticipantResponse(
            person = details.person.toSummaryResponse(),
            role = details.participant.role,
            firstJoinedAt = details.participant.firstJoinedAt,
            lastLeftAt = details.participant.lastLeftAt,
        )

    fun toResponse(details: InterviewCodeDetails): InterviewCodeResponse =
        InterviewCodeResponse(
            interviewId = details.interviewId.value,
            languageId = details.languageId?.value,
            code = details.code,
        )
}
