package ru.ifmo.se.livecoding.application.common

import java.time.Instant
import java.util.UUID

interface EmailService {
    fun sendMissingParticipantReminder(
        toEmail: String,
        interviewId: UUID,
        scheduledStart: Instant,
    )

    fun sendInterviewCancellation(
        toEmail: String,
        vacancyTitle: String,
        scheduledStart: Instant,
    )
}
