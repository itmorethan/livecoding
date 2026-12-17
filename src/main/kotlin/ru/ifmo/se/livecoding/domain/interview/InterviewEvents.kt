package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.common.Event
import ru.ifmo.se.livecoding.domain.common.uuidV7
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant
import java.util.UUID

data class InterviewCancelledEvent(
    val interviewId: InterviewId,
    val candidateId: PersonId,
    val teamleadId: PersonId,
    val participantIds: Set<PersonId>,
    val vacancyTitle: String,
    override val actorId: PersonId?,
    override val eventId: UUID = uuidV7(),
    override val occurredAt: Instant = Instant.now(),
) : Event

data class InterviewParticipantInvitedEvent(
    val interviewId: InterviewId,
    val participantId: PersonId,
    val vacancyTitle: String,
    val scheduledStart: Instant,
    override val actorId: PersonId?,
    override val eventId: UUID = uuidV7(),
    override val occurredAt: Instant = Instant.now(),
) : Event

data class InterviewParticipantRemovedEvent(
    val interviewId: InterviewId,
    val participantId: PersonId,
    val vacancyTitle: String,
    override val actorId: PersonId?,
    override val eventId: UUID = uuidV7(),
    override val occurredAt: Instant = Instant.now(),
) : Event
