package ru.ifmo.se.livecoding.domain.interview

enum class RoomCloseReason {
    COMPLETED,
    CANCELLED,
    TIME_IS_OVER,
    ;

    companion object {
        fun of(status: InterviewStatus): RoomCloseReason =
            when (status) {
                InterviewStatus.COMPLETED -> COMPLETED
                InterviewStatus.CANCELLED -> CANCELLED
                InterviewStatus.SCHEDULED -> TIME_IS_OVER
            }
    }
}
