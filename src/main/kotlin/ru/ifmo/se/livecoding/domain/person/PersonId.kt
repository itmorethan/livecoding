package ru.ifmo.se.livecoding.domain.person

import ru.ifmo.se.livecoding.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class PersonId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): PersonId = PersonId(uuidV7())

        fun from(raw: String): PersonId = PersonId(UUID.fromString(raw))

        fun fromOrNull(raw: String): PersonId? = runCatching { PersonId(UUID.fromString(raw)) }.getOrNull()
    }
}
