package ru.ifmo.se.livecoding.infrastructure.postgres.interview

import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Table
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import java.time.Instant

@Entity
@Table(name = "interview_participant")
class InterviewParticipantEntity(
    @EmbeddedId
    var id: InterviewParticipantKey,
    @Enumerated(EnumType.STRING)
    var role: ParticipantRole,
    var firstJoinedAt: Instant? = null,
    var lastLeftAt: Instant? = null,
    var remindedAt: Instant? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is InterviewParticipantEntity) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
