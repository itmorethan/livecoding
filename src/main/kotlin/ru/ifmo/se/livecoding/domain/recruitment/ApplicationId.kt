package ru.ifmo.se.livecoding.domain.recruitment

import ru.ifmo.se.livecoding.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class ApplicationId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): ApplicationId = ApplicationId(uuidV7())

        fun from(raw: String): ApplicationId = ApplicationId(UUID.fromString(raw))

        fun fromOrNull(raw: String): ApplicationId? = runCatching { ApplicationId(UUID.fromString(raw)) }.getOrNull()
    }
}
