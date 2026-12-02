package ru.ifmo.se.livecoding.presentation.editor

import java.time.Instant
import java.util.UUID

data class RoomJoinedMessage(
    val self: SelfMessage,
    val participants: List<RoomParticipantMessage>,
    val readOnly: Boolean,
    val revision: Int,
    val text: String,
    val languageId: UUID?,
    val cursors: List<CursorMessage>,
    val endsAt: Instant,
    val recordingStatus: String,
    val type: String = "room.joined",
)

data class SelfMessage(
    val personId: UUID?,
    val role: String,
)

data class RoomParticipantMessage(
    val personId: UUID,
    val name: String,
    val role: String,
    val online: Boolean,
)

data class CursorMessage(
    val personId: UUID,
    val revision: Int,
    val ranges: List<RangeMessage>,
)

data class RangeMessage(
    val anchor: Int,
    val head: Int,
)

data class EditorAckMessage(
    val opId: UUID,
    val revision: Int,
    val type: String = "editor.ack",
)

data class EditorOpMessage(
    val revision: Int,
    val opId: UUID,
    val operation: List<Any>,
    val authorId: UUID?,
    val type: String = "editor.op",
)

data class EditorOpsMessage(
    val ops: List<EditorOpMessage>,
    val type: String = "editor.ops",
)

data class EditorResetMessage(
    val revision: Int,
    val text: String,
    val type: String = "editor.reset",
)

data class CursorUpdateMessage(
    val from: UUID,
    val revision: Int,
    val ranges: List<RangeMessage>,
    val type: String = "cursor.update",
)

data class EditorLanguageMessage(
    val from: UUID,
    val languageId: UUID,
    val type: String = "editor.language",
)

data class ParticipantJoinedMessage(
    val personId: UUID,
    val name: String,
    val role: String,
    val type: String = "participant.joined",
)

data class ParticipantLeftMessage(
    val personId: UUID,
    val type: String = "participant.left",
)

data class ParticipantMissingMessage(
    val personId: UUID,
    val type: String = "participant.missing",
)

data class RecordingStatusMessage(
    val status: String,
    val type: String = "recording.status",
)

data class SessionEndingMessage(
    val endsAt: Instant,
    val type: String = "session.ending",
)

data class SessionExtendedMessage(
    val endsAt: Instant,
    val minutes: Int,
    val remainingMinutes: Int,
    val type: String = "session.extended",
)

data class EditorClosedMessage(
    val reason: String,
    val type: String = "editor.closed",
)

data class ErrorMessage(
    val code: String,
    val message: String,
    val opId: UUID?,
    val type: String = "error",
)

data class PongMessage(
    val type: String = "pong",
)
