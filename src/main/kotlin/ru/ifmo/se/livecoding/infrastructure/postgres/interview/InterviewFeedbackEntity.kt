package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.domain.interview.InterviewDecision
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "interview_feedback")
class InterviewFeedbackEntity(
    @Id
    @Column(name = "feedback_id")
    override var id: UUID,
    var interviewId: UUID,
    var review: String,
    var score: Short,
    @Enumerated(EnumType.STRING)
    var decision: InterviewDecision,
) : BasicEntity()
