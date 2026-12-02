package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.UUID

@Embeddable
data class InterviewParticipantKey(
    @Column(name = "interview_id")
    var interviewId: UUID,
    @Column(name = "person_id")
    var personId: UUID,
) : Serializable
