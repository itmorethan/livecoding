package ru.ifmo.se.livecoding.infrastructure.livekit

import io.livekit.server.AccessToken
import io.livekit.server.CanPublish
import io.livekit.server.CanPublishData
import io.livekit.server.CanSubscribe
import io.livekit.server.RoomJoin
import io.livekit.server.RoomName
import io.livekit.server.RoomServiceClient
import livekit.LivekitModels
import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.interview.MediaRoomGateway
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId
import tools.jackson.databind.ObjectMapper

@Component
class LiveKitMediaRoomGateway(
    private val properties: LiveKitProperties,
    private val roomServiceClient: RoomServiceClient,
    private val objectMapper: ObjectMapper,
) : MediaRoomGateway {
    override fun issueToken(
        interviewId: InterviewId,
        person: Person,
        role: ParticipantRole,
    ): String {
        val token = AccessToken(properties.apiKey, properties.apiSecret)
        token.identity = person.id.toString()
        token.name = person.name
        token.metadata = objectMapper.writeValueAsString(mapOf("role" to role.name))
        token.ttl = properties.tokenTtl.toMillis()
        token.addGrants(
            RoomJoin(true),
            RoomName(interviewId.toString()),
            CanPublish(true),
            CanSubscribe(true),
            CanPublishData(true),
        )
        return token.toJwt()
    }

    override fun listParticipantIds(interviewId: InterviewId): Set<PersonId> =
        roomServiceClient
            .listParticipants(interviewId.toString())
            .executeOrThrow()
            .orEmpty()
            .filter { it.kind == LivekitModels.ParticipantInfo.Kind.STANDARD }
            .mapNotNull { PersonId.fromOrNull(it.identity) }
            .toSet()

    override fun removeParticipant(
        interviewId: InterviewId,
        personId: PersonId,
    ) {
        roomServiceClient.removeParticipant(interviewId.toString(), personId.toString()).executeOrThrow()
    }

    override fun deleteRoom(interviewId: InterviewId) {
        roomServiceClient.deleteRoom(interviewId.toString()).executeOrThrow()
    }
}
