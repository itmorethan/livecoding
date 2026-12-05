package ru.ifmo.se.livecoding.application.interview

import org.springframework.stereotype.Service
import ru.ifmo.se.common.datasource.ReadOnlyDataAccess
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewCodeNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewRecordingInProgressException
import ru.ifmo.se.livecoding.domain.interview.InterviewRecordingNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.organization.TeamNotFoundException
import ru.ifmo.se.livecoding.domain.organization.TeamRepository
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.vacancy.VacancyNotFoundException
import ru.ifmo.se.livecoding.domain.vacancy.VacancyRepository

@Service
@ReadOnlyDataAccess
class InterviewResultService(
    private val interviewRepository: InterviewRepository,
    private val vacancyRepository: VacancyRepository,
    private val teamRepository: TeamRepository,
    private val interviewPolicy: InterviewPolicy,
    private val interviewRecordingStorage: InterviewRecordingStorage,
) {
    fun getRecordingUrl(
        caller: Person,
        interviewId: InterviewId,
    ): String {
        val interview = findViewableInterview(caller, interviewId)

        return when (interview.recordingStatus) {
            RecordingStatus.AVAILABLE -> {
                val s3key = interview.videoS3key ?: throw InterviewRecordingNotFoundException()
                interviewRecordingStorage.getPresignedUrl(s3key)
            }

            RecordingStatus.STARTING, RecordingStatus.RECORDING, RecordingStatus.PROCESSING -> {
                throw InterviewRecordingInProgressException()
            }

            RecordingStatus.NONE, RecordingStatus.FAILED, RecordingStatus.EXPIRED -> {
                throw InterviewRecordingNotFoundException()
            }
        }
    }

    fun getCode(
        caller: Person,
        interviewId: InterviewId,
    ): InterviewCodeDetails {
        val interview = findViewableInterview(caller, interviewId)
        val code = interview.finalCode ?: throw InterviewCodeNotFoundException()

        return InterviewCodeDetails(
            interviewId = interview.id,
            languageId = interview.languageId,
            code = code,
        )
    }

    private fun findViewableInterview(
        caller: Person,
        interviewId: InterviewId,
    ): Interview {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()
        val vacancy =
            vacancyRepository.findById(interview.vacancyId)
                ?: throw VacancyNotFoundException()
        val team =
            teamRepository.findById(vacancy.teamId)
                ?: throw TeamNotFoundException()

        interviewPolicy.checkCanViewResults(caller, interview, vacancy, team)
        return interview
    }
}
