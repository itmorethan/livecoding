package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Duration
import java.time.Instant

interface InterviewRepository {
    fun findById(id: InterviewId): Interview?

    fun findRoomsToClose(now: Instant): List<Interview>

    fun findClosedRoomsWithoutCode(endedBefore: Instant): List<Interview>

    fun extend(
        id: InterviewId,
        teamleadId: PersonId,
        minutes: Int,
        minMinutes: Int,
        maxTotalMinutes: Int,
    )

    fun finish(
        id: InterviewId,
        status: InterviewStatus,
        endedAt: Instant,
    ): Boolean

    fun closeRoom(
        id: InterviewId,
        endedAt: Instant,
    ): Boolean

    fun saveFinalCode(
        id: InterviewId,
        code: String,
    )

    fun updateLanguage(
        id: InterviewId,
        languageId: LanguageId,
    )

    fun tryStartRecording(
        id: InterviewId,
        startedAt: Instant,
    ): Boolean

    fun cancelRecordingStart(id: InterviewId)

    fun attachEgress(
        id: InterviewId,
        egressId: String,
    ): RecordingStatus

    fun completeRecording(
        egressId: String,
        videoS3key: String,
    ): Boolean

    fun failRecording(egressId: String): Boolean

    fun expireRecordings(retention: Duration): List<ExpiredRecording>
}
