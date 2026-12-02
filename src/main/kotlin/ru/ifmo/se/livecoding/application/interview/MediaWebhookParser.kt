package ru.ifmo.se.livecoding.application.interview

interface MediaWebhookParser {
    fun parse(
        body: String,
        authorization: String?,
    ): MediaWebhookEvent
}
