package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface JpaInterviewRepository : JpaRepository<InterviewEntity, UUID> {
    @Query(
        value = """
            SELECT * FROM interview
            WHERE ended_at IS NULL AND status = 'SCHEDULED' AND scheduled_end <= :now
        """,
        nativeQuery = true,
    )
    fun findRoomsToClose(
        @Param("now") now: Instant,
    ): List<InterviewEntity>

    @Query(
        value = """
            SELECT * FROM interview
            WHERE ended_at IS NOT NULL AND ended_at < :endedBefore
              AND final_code IS NULL AND recording_status <> 'EXPIRED'
        """,
        nativeQuery = true,
    )
    fun findClosedRoomsWithoutCode(
        @Param("endedBefore") endedBefore: Instant,
    ): List<InterviewEntity>

    @Query(
        value = """
            SELECT CAST(extend_interview(:interviewId, :teamleadId, :minutes, :minMinutes, :maxTotalMinutes) AS TEXT)
        """,
        nativeQuery = true,
    )
    fun extend(
        @Param("interviewId") interviewId: UUID,
        @Param("teamleadId") teamleadId: UUID,
        @Param("minutes") minutes: Int,
        @Param("minMinutes") minMinutes: Int,
        @Param("maxTotalMinutes") maxTotalMinutes: Int,
    ): String

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview
            SET status = :status,
                ended_at = COALESCE(ended_at, :endedAt),
                recording_status = CASE
                    WHEN recording_status IN ('STARTING', 'RECORDING') THEN 'PROCESSING'
                    ELSE recording_status
                END
            WHERE interview_id = :interviewId AND status = 'SCHEDULED'
        """,
        nativeQuery = true,
    )
    fun finish(
        @Param("interviewId") interviewId: UUID,
        @Param("status") status: String,
        @Param("endedAt") endedAt: Instant,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview
            SET ended_at = :endedAt,
                recording_status = CASE
                    WHEN recording_status IN ('STARTING', 'RECORDING') THEN 'PROCESSING'
                    ELSE recording_status
                END
            WHERE interview_id = :interviewId AND status = 'SCHEDULED'
              AND ended_at IS NULL AND scheduled_end <= :endedAt
        """,
        nativeQuery = true,
    )
    fun closeRoom(
        @Param("interviewId") interviewId: UUID,
        @Param("endedAt") endedAt: Instant,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview SET final_code = :code
            WHERE interview_id = :interviewId AND ended_at IS NOT NULL
              AND final_code IS NULL AND recording_status <> 'EXPIRED'
        """,
        nativeQuery = true,
    )
    fun saveFinalCode(
        @Param("interviewId") interviewId: UUID,
        @Param("code") code: String,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = "UPDATE interview SET language_id = :languageId WHERE interview_id = :interviewId AND ended_at IS NULL",
        nativeQuery = true,
    )
    fun updateLanguage(
        @Param("interviewId") interviewId: UUID,
        @Param("languageId") languageId: UUID,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview
            SET recording_status = 'STARTING', started_at = COALESCE(started_at, :startedAt)
            WHERE interview_id = :interviewId AND recording_status = 'NONE'
              AND status = 'SCHEDULED' AND ended_at IS NULL
        """,
        nativeQuery = true,
    )
    fun tryStartRecording(
        @Param("interviewId") interviewId: UUID,
        @Param("startedAt") startedAt: Instant,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview SET recording_status = 'NONE'
            WHERE interview_id = :interviewId AND egress_id IS NULL
              AND recording_status IN ('STARTING', 'PROCESSING')
        """,
        nativeQuery = true,
    )
    fun cancelRecordingStart(
        @Param("interviewId") interviewId: UUID,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview
            SET egress_id = :egressId,
                recording_status = CASE WHEN recording_status = 'STARTING' THEN 'RECORDING' ELSE recording_status END
            WHERE interview_id = :interviewId AND egress_id IS NULL
        """,
        nativeQuery = true,
    )
    fun attachEgress(
        @Param("interviewId") interviewId: UUID,
        @Param("egressId") egressId: String,
    ): Int

    @Query(value = "SELECT recording_status FROM interview WHERE interview_id = :interviewId", nativeQuery = true)
    fun findRecordingStatus(
        @Param("interviewId") interviewId: UUID,
    ): String?

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview SET recording_status = 'AVAILABLE', video_s3key = :videoS3key
            WHERE egress_id = :egressId AND recording_status IN ('STARTING', 'RECORDING', 'PROCESSING')
        """,
        nativeQuery = true,
    )
    fun completeRecording(
        @Param("egressId") egressId: String,
        @Param("videoS3key") videoS3key: String,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview SET recording_status = 'FAILED'
            WHERE egress_id = :egressId AND recording_status IN ('STARTING', 'RECORDING', 'PROCESSING')
        """,
        nativeQuery = true,
    )
    fun failRecording(
        @Param("egressId") egressId: String,
    ): Int

    @Query(
        value = """
            SELECT expired_interview_id, expired_video_s3key
            FROM expire_interview_recordings(CAST(:retention AS INTERVAL))
        """,
        nativeQuery = true,
    )
    fun expireRecordings(
        @Param("retention") retention: String,
    ): List<Array<Any?>>
}
