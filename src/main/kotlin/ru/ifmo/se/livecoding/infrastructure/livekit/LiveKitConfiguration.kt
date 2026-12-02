package ru.ifmo.se.livecoding.infrastructure.livekit

import io.livekit.server.EgressServiceClient
import io.livekit.server.RoomServiceClient
import io.livekit.server.WebhookReceiver
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class LiveKitConfiguration(
    private val properties: LiveKitProperties,
) {
    @Bean
    fun roomServiceClient(): RoomServiceClient = RoomServiceClient.createClient(properties.apiUrl, properties.apiKey, properties.apiSecret)

    @Bean
    fun egressServiceClient(): EgressServiceClient =
        EgressServiceClient.createClient(properties.apiUrl, properties.apiKey, properties.apiSecret)

    @Bean
    fun webhookReceiver(): WebhookReceiver = WebhookReceiver(properties.apiKey, properties.apiSecret)
}
