package ru.ifmo.se.livecoding.application.interview

import java.time.Duration

interface LiveCodingSettings {
    val roomOpensBefore: Duration
    val extensionMinMinutes: Int
    val extensionMaxTotalMinutes: Int
    val missingParticipantGrace: Duration
    val endingNotice: Duration
    val retention: Duration
    val mediaServerUrl: String

    fun editorWebsocketUrl(interviewId: String): String
}
