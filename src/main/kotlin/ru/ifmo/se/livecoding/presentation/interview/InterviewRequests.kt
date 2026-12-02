package ru.ifmo.se.livecoding.presentation.interview

import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotNull
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus

data class InterviewExtensionRequest(
    @field:NotNull
    @field:Min(1)
    val minutes: Int?,
)

data class InterviewStatusRequest(
    @field:NotNull
    val status: InterviewStatus?,
)
