package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.EntityManager
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import ru.ifmo.se.livecoding.domain.interview.ExpiredRecording
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewBadRequestException
import ru.ifmo.se.livecoding.domain.interview.InterviewExtensionException
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.infrastructure.postgres.common.findPostgresError
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Repository
class InterviewRepositoryImpl(
    private val repo: JpaInterviewRepository,
    private val mapper: InterviewEntityMapper,
    private val entityManager: EntityManager,
) : InterviewRepository {
    override fun findById(id: InterviewId): Interview? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findRoomsToClose(now: Instant): List<Interview> = repo.findRoomsToClose(now).map(mapper::toDomain)

    override fun findClosedRoomsWithoutCode(endedBefore: Instant): List<Interview> =
        repo.findClosedRoomsWithoutCode(endedBefore).map(mapper::toDomain)

    @Transactional
    override fun extend(
        id: InterviewId,
        teamleadId: PersonId,
        minutes: Int,
        minMinutes: Int,
        maxTotalMinutes: Int,
    ) {
        try {
            repo.extend(id.value, teamleadId.value, minutes, minMinutes, maxTotalMinutes)
            entityManager.clear()
        } catch (ex: RuntimeException) {
            val error = ex.findPostgresError() ?: throw ex
            throw when (error.sqlState) {
                SQLSTATE_NO_DATA_FOUND -> InterviewNotFoundException()
                SQLSTATE_INSUFFICIENT_PRIVILEGE -> AccessDeniedException(error.message)
                SQLSTATE_INVALID_PARAMETER_VALUE -> InterviewBadRequestException(error.message)
                SQLSTATE_NOT_IN_PREREQUISITE_STATE -> InterviewExtensionException(error.message)
                else -> ex
            }
        }
    }

    @Transactional
    override fun finish(
        id: InterviewId,
        status: InterviewStatus,
        endedAt: Instant,
    ): Boolean = repo.finish(id.value, status.name, endedAt) > 0

    @Transactional
    override fun closeRoom(
        id: InterviewId,
        endedAt: Instant,
    ): Boolean = repo.closeRoom(id.value, endedAt) > 0

    @Transactional
    override fun saveFinalCode(
        id: InterviewId,
        code: String,
    ) {
        repo.saveFinalCode(id.value, code)
    }

    @Transactional
    override fun updateLanguage(
        id: InterviewId,
        languageId: LanguageId,
    ) {
        repo.updateLanguage(id.value, languageId.value)
    }

    @Transactional
    override fun tryStartRecording(
        id: InterviewId,
        startedAt: Instant,
    ): Boolean = repo.tryStartRecording(id.value, startedAt) > 0

    @Transactional
    override fun cancelRecordingStart(id: InterviewId) {
        repo.cancelRecordingStart(id.value)
    }

    @Transactional
    override fun attachEgress(
        id: InterviewId,
        egressId: String,
    ): RecordingStatus {
        repo.attachEgress(id.value, egressId)
        return repo.findRecordingStatus(id.value)?.let(RecordingStatus::valueOf) ?: RecordingStatus.NONE
    }

    @Transactional
    override fun completeRecording(
        egressId: String,
        videoS3key: String,
    ): Boolean = repo.completeRecording(egressId, videoS3key) > 0

    @Transactional
    override fun failRecording(egressId: String): Boolean = repo.failRecording(egressId) > 0

    @Transactional
    override fun expireRecordings(retention: Duration): List<ExpiredRecording> =
        repo.expireRecordings("${retention.toSeconds()} seconds").map { row ->
            ExpiredRecording(
                interviewId = InterviewId(row[0] as UUID),
                videoS3key = row[1] as String?,
            )
        }

    private companion object {
        private const val SQLSTATE_NO_DATA_FOUND = "P0002"
        private const val SQLSTATE_INSUFFICIENT_PRIVILEGE = "42501"
        private const val SQLSTATE_INVALID_PARAMETER_VALUE = "22023"
        private const val SQLSTATE_NOT_IN_PREREQUISITE_STATE = "55000"
    }
}
