package ru.ifmo.se.livecoding.domain.interview

interface InterviewFeedbackRepository {
    fun findByInterviewId(interviewId: InterviewId): InterviewFeedback?
}
