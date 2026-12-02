package ru.ifmo.se.livecoding.domain.editor

import ru.ifmo.se.livecoding.domain.common.uuidV7
import java.util.UUID

@JvmInline
value class OperationId(
    val value: UUID,
) {
    override fun toString(): String = value.toString()

    companion object {
        fun generate(): OperationId = OperationId(uuidV7())

        fun from(raw: String): OperationId = OperationId(UUID.fromString(raw))

        fun fromOrNull(raw: String): OperationId? = runCatching { OperationId(UUID.fromString(raw)) }.getOrNull()
    }
}
