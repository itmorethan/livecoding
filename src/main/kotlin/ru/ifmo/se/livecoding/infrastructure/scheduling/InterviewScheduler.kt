package ru.ifmo.se.livecoding.infrastructure.scheduling

import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.interview.InterviewMaintenanceService

@Component
class InterviewScheduler(
    private val interviewMaintenanceService: InterviewMaintenanceService,
) {
    @Scheduled(
        initialDelayString = "\${app.live-coding.schedule.close-rooms-delay}",
        fixedDelayString = "\${app.live-coding.schedule.close-rooms-delay}",
    )
    fun closeExpiredRooms() {
        interviewMaintenanceService.closeExpiredRooms()
        interviewMaintenanceService.finalizeClosedRooms()
    }

    @Scheduled(fixedDelayString = "\${app.live-coding.schedule.session-ending-delay}")
    fun notifyEndingSessions() {
        interviewMaintenanceService.notifyEndingSessions()
        interviewMaintenanceService.closeIdleConnections()
    }

    @Scheduled(fixedDelayString = "\${app.live-coding.schedule.reminders-delay}")
    fun remindMissingParticipants() {
        interviewMaintenanceService.remindMissingParticipants()
    }

    @Scheduled(cron = "\${app.live-coding.schedule.expiration-cron}")
    fun expireRecordings() {
        interviewMaintenanceService.expireRecordings()
    }
}
