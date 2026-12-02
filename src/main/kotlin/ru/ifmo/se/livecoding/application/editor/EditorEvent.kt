package ru.ifmo.se.livecoding.application.editor

import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.SelectionRange
import ru.ifmo.se.livecoding.domain.editor.TextOperation
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant

sealed interface EditorEvent {
    data class RoomJoined(
        val self: EditorClient,
        val participants: List<RoomParticipant>,
        val revision: Int,
        val text: String,
        val languageId: LanguageId?,
        val cursors: List<RoomCursor>,
        val endsAt: Instant,
        val recordingStatus: RecordingStatus,
    ) : EditorEvent

    data class Ack(
        val opId: OperationId,
        val revision: Int,
    ) : EditorEvent

    data class Operation(
        val revision: Int,
        val opId: OperationId,
        val operation: TextOperation,
        val authorId: PersonId?,
    ) : EditorEvent

    data class Operations(
        val operations: List<Operation>,
    ) : EditorEvent

    data class Reset(
        val revision: Int,
        val text: String,
    ) : EditorEvent

    data class CursorMoved(
        val from: PersonId,
        val revision: Int,
        val ranges: List<SelectionRange>,
    ) : EditorEvent

    data class LanguageChanged(
        val from: PersonId,
        val languageId: LanguageId,
    ) : EditorEvent

    data class ParticipantJoined(
        val personId: PersonId,
        val name: String,
        val role: ParticipantRole,
    ) : EditorEvent

    data class ParticipantLeft(
        val personId: PersonId,
    ) : EditorEvent

    data class ParticipantMissing(
        val personId: PersonId,
    ) : EditorEvent

    data class RecordingStatusChanged(
        val status: RecordingStatus,
    ) : EditorEvent

    data class SessionEnding(
        val endsAt: Instant,
    ) : EditorEvent

    data class SessionExtended(
        val endsAt: Instant,
        val minutes: Int,
        val remainingMinutes: Int,
    ) : EditorEvent

    data class Closed(
        val reason: EditorClosedReason,
    ) : EditorEvent

    data class Error(
        val code: EditorErrorCode,
        val message: String,
        val opId: OperationId? = null,
    ) : EditorEvent

    data object Pong : EditorEvent
}

data class RoomParticipant(
    val personId: PersonId,
    val name: String,
    val role: ParticipantRole,
    val online: Boolean,
)

data class RoomCursor(
    val personId: PersonId,
    val revision: Int,
    val ranges: List<SelectionRange>,
)

enum class EditorClosedReason {
    COMPLETED,
    CANCELLED,
    TIME_IS_OVER,
    REMOVED,
}

enum class EditorErrorCode {
    BAD_MESSAGE,
    FORBIDDEN,
    INVALID_REVISION,
    INVALID_OPERATION,
    DOCUMENT_TOO_LARGE,
    UNKNOWN_LANGUAGE,
    INTERNAL_ERROR,
}
