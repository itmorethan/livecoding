package ru.ifmo.se.livecoding.application.interview

import java.time.Duration

interface InterviewRecordingStorage {
    fun getPresignedUrl(
        s3key: String,
        duration: Duration = Duration.ofHours(1),
    ): String

    fun delete(s3key: String)
}
