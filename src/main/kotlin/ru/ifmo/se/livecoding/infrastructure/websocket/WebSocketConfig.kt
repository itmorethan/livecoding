package ru.ifmo.se.livecoding.infrastructure.websocket

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.socket.config.annotation.EnableWebSocket
import org.springframework.web.socket.config.annotation.WebSocketConfigurer
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry
import org.springframework.web.socket.server.standard.ServletServerContainerFactoryBean
import ru.ifmo.se.livecoding.infrastructure.config.EditorProperties
import ru.ifmo.se.livecoding.presentation.editor.EditorWebSocketHandler

@Configuration
@EnableWebSocket
class WebSocketConfig(
    private val editorWebSocketHandler: EditorWebSocketHandler,
    private val editorHandshakeInterceptor: EditorHandshakeInterceptor,
    private val editorProperties: EditorProperties,
) : WebSocketConfigurer {
    override fun registerWebSocketHandlers(registry: WebSocketHandlerRegistry) {
        registry
            .addHandler(editorWebSocketHandler, "/ws/interviews/*")
            .addInterceptors(editorHandshakeInterceptor)
            .setAllowedOriginPatterns(*editorProperties.allowedOrigins.toTypedArray())
    }

    @Bean
    fun createWebSocketContainer(): ServletServerContainerFactoryBean =
        ServletServerContainerFactoryBean().apply {
            setMaxTextMessageBufferSize(editorProperties.maxMessageSize)
            setMaxBinaryMessageBufferSize(MAX_BINARY_MESSAGE_SIZE)
        }

    private companion object {
        private const val MAX_BINARY_MESSAGE_SIZE = 1024
    }
}
