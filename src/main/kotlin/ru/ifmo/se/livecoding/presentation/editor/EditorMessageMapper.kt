package ru.ifmo.se.livecoding.presentation.editor

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.editor.EditorEvent
import ru.ifmo.se.livecoding.domain.editor.SelectionRange

@Component
class EditorMessageMapper {
    fun toMessage(event: EditorEvent): Any =
        when (event) {
            is EditorEvent.RoomJoined -> {
                RoomJoinedMessage(
                    self = SelfMessage(event.self.personId?.value, event.self.role.name),
                    participants =
                        event.participants.map {
                            RoomParticipantMessage(it.personId.value, it.name, it.role.name, it.online)
                        },
                    readOnly = event.self.readOnly,
                    revision = event.revision,
                    text = event.text,
                    languageId = event.languageId?.value,
                    cursors = event.cursors.map { CursorMessage(it.personId.value, it.revision, it.ranges.toMessages()) },
                    endsAt = event.endsAt,
                    recordingStatus = event.recordingStatus.name,
                )
            }

            is EditorEvent.Ack -> {
                EditorAckMessage(event.opId.value, event.revision)
            }

            is EditorEvent.Operation -> {
                event.toMessage()
            }

            is EditorEvent.Operations -> {
                EditorOpsMessage(event.operations.map { it.toMessage() })
            }

            is EditorEvent.Reset -> {
                EditorResetMessage(event.revision, event.text)
            }

            is EditorEvent.CursorMoved -> {
                CursorUpdateMessage(event.from.value, event.revision, event.ranges.toMessages())
            }

            is EditorEvent.LanguageChanged -> {
                EditorLanguageMessage(event.from.value, event.languageId.value)
            }

            is EditorEvent.ParticipantJoined -> {
                ParticipantJoinedMessage(event.personId.value, event.name, event.role.name)
            }

            is EditorEvent.ParticipantLeft -> {
                ParticipantLeftMessage(event.personId.value)
            }

            is EditorEvent.ParticipantMissing -> {
                ParticipantMissingMessage(event.personId.value)
            }

            is EditorEvent.RecordingStatusChanged -> {
                RecordingStatusMessage(event.status.name)
            }

            is EditorEvent.SessionEnding -> {
                SessionEndingMessage(event.endsAt)
            }

            is EditorEvent.SessionExtended -> {
                SessionExtendedMessage(event.endsAt, event.minutes, event.remainingMinutes)
            }

            is EditorEvent.Closed -> {
                EditorClosedMessage(event.reason.name)
            }

            is EditorEvent.Error -> {
                ErrorMessage(event.code.name, event.message, event.opId?.value)
            }

            EditorEvent.Pong -> {
                PongMessage()
            }
        }

    private fun EditorEvent.Operation.toMessage(): EditorOpMessage =
        EditorOpMessage(
            revision = revision,
            opId = opId.value,
            operation = operation.toWire(),
            authorId = authorId?.value,
        )

    private fun List<SelectionRange>.toMessages(): List<RangeMessage> = map { RangeMessage(it.anchor, it.head) }
}
