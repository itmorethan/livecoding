package ru.ifmo.se.livecoding.infrastructure.postgres.editor

import jakarta.persistence.Column
import jakarta.persistence.Embeddable
import java.io.Serializable
import java.util.UUID

@Embeddable
data class CodeUpdateKey(
    @Column(name = "interview_id")
    var interviewId: UUID,
    @Column(name = "revision")
    var revision: Int,
) : Serializable
