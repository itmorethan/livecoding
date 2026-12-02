package ru.ifmo.se.livecoding.infrastructure.livekit

import io.livekit.server.EgressServiceClient
import livekit.LivekitEgress
import livekit.LivekitModels
import org.springframework.stereotype.Component
import org.springframework.web.util.UriComponentsBuilder
import ru.ifmo.se.livecoding.application.interview.LiveCodingSettings
import ru.ifmo.se.livecoding.application.interview.RecordingGateway
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.infrastructure.security.jwt.RecorderTokenService
import java.time.Duration

@Component
class LiveKitRecordingGateway(
    private val properties: LiveKitProperties,
    private val egressServiceClient: EgressServiceClient,
    private val recorderTokenService: RecorderTokenService,
    private val liveCodingSettings: LiveCodingSettings,
) : RecordingGateway {
    override fun start(interview: Interview): String {
        val recording = properties.recording
        if (!recording.enabled) {
            throw LiveKitException("The recording is disabled.")
        }

        val output =
            LivekitEgress.EncodedFileOutput
                .newBuilder()
                .setFileType(LivekitEgress.EncodedFileType.MP4)
                .setFilepath(recording.filepath.replace("{interviewId}", interview.id.toString()))
                .setS3(
                    LivekitEgress.S3Upload
                        .newBuilder()
                        .setAccessKey(recording.s3.accessKey)
                        .setSecret(recording.s3.secretKey)
                        .setRegion(recording.s3.region)
                        .setEndpoint(recording.s3.endpoint)
                        .setBucket(recording.s3.bucket)
                        .setForcePathStyle(recording.s3.forcePathStyle),
                ).build()

        val options =
            LivekitEgress.EncodingOptions
                .newBuilder()
                .setWidth(recording.width)
                .setHeight(recording.height)
                .setFramerate(recording.framerate)
                .setVideoBitrate(recording.videoBitrate)
                .setAudioBitrate(recording.audioBitrate)
                .setVideoCodec(LivekitModels.VideoCodec.H264_MAIN)
                .setAudioCodec(LivekitModels.AudioCodec.AAC)
                .build()

        val egress =
            egressServiceClient
                .startRoomCompositeEgress(
                    interview.id.toString(),
                    output,
                    recording.layout,
                    null,
                    options,
                    false,
                    false,
                    customBaseUrl(interview),
                ).executeOrThrow()
                ?: throw LiveKitException("LiveKit returned no egress.")

        return egress.egressId
    }

    override fun stop(egressId: String) {
        egressServiceClient.stopEgress(egressId).executeOrThrow()
    }

    private fun customBaseUrl(interview: Interview): String {
        val templateUrl = properties.recording.templateUrl?.takeIf { it.isNotBlank() } ?: return ""
        val expiresAt =
            interview.scheduledEnd
                .plusSeconds(liveCodingSettings.extensionMaxTotalMinutes * 60L)
                .plus(RECORDER_TOKEN_GRACE)

        return UriComponentsBuilder
            .fromUriString(templateUrl)
            .pathSegment(interview.id.toString(), recorderTokenService.issue(interview.id, expiresAt))
            .build()
            .toUriString()
    }

    private companion object {
        private val RECORDER_TOKEN_GRACE = Duration.ofMinutes(30)
    }
}
