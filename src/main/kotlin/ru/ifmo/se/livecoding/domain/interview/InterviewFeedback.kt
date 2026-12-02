package ru.ifmo.se.livecoding.domain.interview

data class InterviewFeedback(
    val id: InterviewFeedbackId,
    val interviewId: InterviewId,
    val review: String,
    val score: Short,
    val decision: InterviewDecision,
)
