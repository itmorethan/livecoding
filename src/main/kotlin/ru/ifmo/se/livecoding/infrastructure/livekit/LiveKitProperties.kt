package ru.ifmo.se.livecoding.infrastructure.livekit

import org.springframework.boot.context.properties.ConfigurationProperties
import java.time.Duration

@ConfigurationProperties(prefix = "app.livekit")
data class LiveKitProperties(
    val apiUrl: String,
    val apiKey: String,
    val apiSecret: String,
    val tokenTtl: Duration,
    val recording: Recording,
) {
    data class Recording(
        val enabled: Boolean,
        val layout: String,
        val templateUrl: String?,
        val filepath: String,
        val width: Int,
        val height: Int,
        val framerate: Int,
        val videoBitrate: Int,
        val audioBitrate: Int,
        val s3: S3,
    )

    data class S3(
        val bucket: String,
        val endpoint: String,
        val region: String,
        val accessKey: String,
        val secretKey: String,
        val forcePathStyle: Boolean,
    )
}
