package ru.ifmo.se.livecoding.presentation.webhook

import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import ru.ifmo.se.livecoding.application.interview.MediaWebhookService

@RestController
@RequestMapping("/api/webhooks/livekit")
class LiveKitWebhookController(
    private val mediaWebhookService: MediaWebhookService,
) {
    @PostMapping(consumes = ["application/webhook+json", "application/json"])
    fun receive(
        @RequestHeader(HttpHeaders.AUTHORIZATION, required = false) authorization: String?,
        @RequestBody body: String,
    ): ResponseEntity<Void> {
        mediaWebhookService.handle(body, authorization)
        return ResponseEntity.ok().build()
    }
}
