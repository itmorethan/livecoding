package ru.ifmo.se.livecoding.infrastructure.config

import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import ru.ifmo.se.livecoding.infrastructure.livekit.LiveKitProperties
import ru.ifmo.se.livecoding.infrastructure.security.jwt.RecorderTokenProperties
import java.time.Clock

@Configuration
@EnableConfigurationProperties(
    LiveCodingProperties::class,
    EditorProperties::class,
    LiveKitProperties::class,
    RecorderTokenProperties::class,
)
class ApplicationConfig {
    @Bean
    fun clock(): Clock = Clock.systemUTC()
}
