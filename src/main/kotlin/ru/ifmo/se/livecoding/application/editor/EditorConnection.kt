package ru.ifmo.se.livecoding.application.editor

import java.time.Instant

interface EditorConnection {
    val lastActivityAt: Instant

    fun send(event: EditorEvent)

    fun close(code: EditorCloseCode)
}

enum class EditorCloseCode(
    val code: Int,
    val reason: String,
) {
    ROOM_CLOSED(4000, "The room is closed."),
    REPLACED(4001, "Replaced by a newer connection."),
    IDLE(4002, "No messages for too long."),
    REMOVED(4003, "Removed from the interview."),
    VIOLATIONS(4008, "Repeated violations of the protocol."),
}
