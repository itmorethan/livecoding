package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

interface JpaInterviewParticipantRepository : JpaRepository<InterviewParticipantEntity, InterviewParticipantKey> {
    fun findByIdInterviewId(interviewId: UUID): List<InterviewParticipantEntity>

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview_participant SET first_joined_at = COALESCE(first_joined_at, :joinedAt)
            WHERE interview_id = :interviewId AND person_id = :personId
        """,
        nativeQuery = true,
    )
    fun markJoined(
        @Param("interviewId") interviewId: UUID,
        @Param("personId") personId: UUID,
        @Param("joinedAt") joinedAt: Instant,
    ): Int

    @Modifying(clearAutomatically = true)
    @Query(
        value = """
            UPDATE interview_participant SET last_left_at = :leftAt
            WHERE interview_id = :interviewId AND person_id = :personId
        """,
        nativeQuery = true,
    )
    fun markLeft(
        @Param("interviewId") interviewId: UUID,
        @Param("personId") personId: UUID,
        @Param("leftAt") leftAt: Instant,
    ): Int

    @Query(
        value = """
            SELECT missing_interview_id, missing_person_id
            FROM mark_missing_participants(CAST(:grace AS INTERVAL))
        """,
        nativeQuery = true,
    )
    fun markMissing(
        @Param("grace") grace: String,
    ): List<Array<Any?>>
}
