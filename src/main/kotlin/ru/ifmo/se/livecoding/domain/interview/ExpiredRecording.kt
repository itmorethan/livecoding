package ru.ifmo.se.livecoding.domain.interview

data class ExpiredRecording(
    val interviewId: InterviewId,
    val videoS3key: String?,
)
