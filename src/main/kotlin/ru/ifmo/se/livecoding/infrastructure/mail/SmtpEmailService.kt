package ru.ifmo.se.livecoding.infrastructure.mail

import org.springframework.mail.SimpleMailMessage
import org.springframework.mail.javamail.JavaMailSender
import org.springframework.stereotype.Service
import ru.ifmo.se.livecoding.application.common.EmailService
import java.time.Instant
import java.util.UUID

@Service
class SmtpEmailService(
    private val mailSender: JavaMailSender,
) : EmailService {
    override fun sendMissingParticipantReminder(
        toEmail: String,
        interviewId: UUID,
        scheduledStart: Instant,
    ) {
        val message =
            SimpleMailMessage().apply {
                setTo(toEmail)
                subject = "ITMO're than team - Interview Reminder"
                text =
                    """
                    Hello,
                    The live-coding interview started at $scheduledStart and you have not joined the room yet.
                    Interview ID: $interviewId
                    """.trimIndent()
            }
        mailSender.send(message)
    }

    override fun sendInterviewCancellation(
        toEmail: String,
        vacancyTitle: String,
        scheduledStart: Instant,
    ) {
        val message =
            SimpleMailMessage().apply {
                setTo(toEmail)
                subject = "ITMO're than team - Interview Cancelled"
                text =
                    """
                    Hello,
                    We regret to inform you that the interview for '$vacancyTitle' scheduled for $scheduledStart has been cancelled.
                    """.trimIndent()
            }
        mailSender.send(message)
    }
}
