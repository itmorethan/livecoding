package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.interview.InterviewFeedback
import ru.ifmo.se.livecoding.domain.interview.InterviewFeedbackId
import ru.ifmo.se.livecoding.domain.interview.InterviewFeedbackRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewId

@Repository
class InterviewFeedbackRepositoryImpl(
    private val repo: JpaInterviewFeedbackRepository,
) : InterviewFeedbackRepository {
    override fun findByInterviewId(interviewId: InterviewId): InterviewFeedback? =
        repo.findByInterviewId(interviewId.value)?.let {
            InterviewFeedback(
                id = InterviewFeedbackId(it.id),
                interviewId = InterviewId(it.interviewId),
                review = it.review,
                score = it.score,
                decision = it.decision,
            )
        }
}
