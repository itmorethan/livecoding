package ru.ifmo.se.livecoding.domain.common

import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant
import java.util.UUID

interface Event {
    val eventId: UUID
    val occurredAt: Instant
    val actorId: PersonId?
}
