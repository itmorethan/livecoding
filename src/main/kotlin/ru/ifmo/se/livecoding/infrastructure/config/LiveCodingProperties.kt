package ru.ifmo.se.livecoding.infrastructure.config

import org.springframework.boot.context.properties.ConfigurationProperties
import ru.ifmo.se.livecoding.application.interview.LiveCodingSettings
import java.time.Duration

@ConfigurationProperties(prefix = "app.live-coding")
data class LiveCodingProperties(
    override val roomOpensBefore: Duration,
    override val extensionMinMinutes: Int,
    override val extensionMaxTotalMinutes: Int,
    override val missingParticipantGrace: Duration,
    override val endingNotice: Duration,
    override val retention: Duration,
    override val mediaServerUrl: String,
    val editorWebsocketUrlTemplate: String,
) : LiveCodingSettings {
    override fun editorWebsocketUrl(interviewId: String): String = editorWebsocketUrlTemplate.format(interviewId)
}
