package ru.ifmo.se.livecoding.application.interview

import ru.ifmo.se.livecoding.domain.interview.Interview

interface RecordingGateway {
    fun start(interview: Interview): String

    fun stop(egressId: String)
}
