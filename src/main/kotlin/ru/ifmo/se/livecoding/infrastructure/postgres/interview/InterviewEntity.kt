package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "interview")
class InterviewEntity(
    @Id
    @Column(name = "interview_id")
    override var id: UUID,
    var candidateId: UUID,
    var teamleadId: UUID,
    var vacancyId: UUID,
    @Column(name = "video_s3key")
    var videoS3key: String?,
    var scheduledStart: Instant,
    var scheduledEnd: Instant,
    @Enumerated(EnumType.STRING)
    var status: InterviewStatus,
    var extendedMinutes: Short,
    var languageId: UUID?,
    var startedAt: Instant?,
    var endedAt: Instant?,
    @Enumerated(EnumType.STRING)
    var recordingStatus: RecordingStatus,
    var egressId: String?,
    var finalCode: String?,
) : BasicEntity()
