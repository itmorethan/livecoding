package ru.ifmo.se.livecoding.application.editor

import org.slf4j.LoggerFactory
import org.springframework.security.access.AccessDeniedException
import org.springframework.stereotype.Service
import ru.ifmo.se.livecoding.application.interview.LiveCodingSettings
import ru.ifmo.se.livecoding.domain.editor.CodeUpdate
import ru.ifmo.se.livecoding.domain.editor.CodeUpdateRepository
import ru.ifmo.se.livecoding.domain.editor.InvalidOperationException
import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.SelectionRange
import ru.ifmo.se.livecoding.domain.editor.TextOperation
import ru.ifmo.se.livecoding.domain.interview.Interview
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.InterviewNotFoundException
import ru.ifmo.se.livecoding.domain.interview.InterviewParticipantRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRepository
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomClosedException
import ru.ifmo.se.livecoding.domain.interview.InterviewRoomNotOpenException
import ru.ifmo.se.livecoding.domain.interview.InterviewStatus
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.interview.RoomCloseReason
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.language.LanguageRepository
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.person.PersonRepository
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.util.concurrent.ConcurrentHashMap
import kotlin.concurrent.withLock

@Service
class EditorSessionService(
    private val interviewRepository: InterviewRepository,
    private val interviewParticipantRepository: InterviewParticipantRepository,
    private val personRepository: PersonRepository,
    private val codeUpdateRepository: CodeUpdateRepository,
    private val languageRepository: LanguageRepository,
    private val editorSettings: EditorSettings,
    private val liveCodingSettings: LiveCodingSettings,
    private val clock: Clock,
) {
    private val log = LoggerFactory.getLogger(EditorSessionService::class.java)
    private val rooms = ConcurrentHashMap<InterviewId, EditorRoom>()

    fun connect(
        interviewId: InterviewId,
        principal: EditorPrincipal,
        connection: EditorConnection,
    ): EditorSession {
        while (true) {
            val room = rooms[interviewId] ?: loadRoom(interviewId).let { rooms.putIfAbsent(interviewId, it) ?: it }
            room.lock.withLock {
                if (room.evicted) {
                    return@withLock null
                }

                if (room.closed || !isOpen(interviewRepository.findById(interviewId), clock.instant())) {
                    throw InterviewRoomClosedException()
                }

                val client = resolveClient(room, principal)
                val session = EditorSession(interviewId, client, connection, room)
                val previous = room.connections.put(client.key, session)

                connection.send(
                    EditorEvent.RoomJoined(
                        self = client,
                        participants = room.participants(),
                        revision = room.document.revision,
                        text = room.document.text,
                        languageId = room.languageId,
                        cursors = room.cursors.values.filter { it.personId != client.personId },
                        endsAt = room.endsAt,
                        recordingStatus = room.recordingStatus,
                    ),
                )

                if (previous != null) {
                    previous.connection.close(EditorCloseCode.REPLACED)
                } else if (client.personId != null) {
                    val member = checkNotNull(room.members[client.personId])
                    room.broadcast(EditorEvent.ParticipantJoined(member.personId, member.name, member.role), except = session)
                }
                return session
            }
        }
    }

    fun disconnect(session: EditorSession) {
        val room = session.room
        room.lock.withLock {
            if (!room.isConnected(session)) {
                return
            }
            room.connections.remove(session.client.key)

            session.client.personId?.let { personId ->
                room.cursors.remove(personId)
                room.broadcast(EditorEvent.ParticipantLeft(personId))
            }

            if (room.connections.isEmpty() && !room.closed) {
                room.evicted = true
                rooms.remove(room.interviewId, room)
            }
        }
    }

    fun applyOperation(
        session: EditorSession,
        revision: Int,
        opId: OperationId,
        operation: List<Any?>,
    ) {
        val room = session.room
        room.lock.withLock {
            if (room.closed || !room.isConnected(session)) {
                return
            }
            if (session.client.readOnly) {
                session.connection.send(EditorEvent.Error(EditorErrorCode.FORBIDDEN, "The recorder can not edit the code.", opId))
                return
            }

            room.revisionOf(opId)?.let {
                session.connection.send(EditorEvent.Ack(opId, it))
                return
            }

            if (revision < 0 || revision > room.document.revision) {
                reject(session, EditorErrorCode.INVALID_REVISION, "Unknown revision $revision.", opId)
                return
            }

            val transformed =
                try {
                    transform(room, TextOperation.fromWire(operation), revision)
                } catch (ex: InvalidOperationException) {
                    reject(session, EditorErrorCode.INVALID_OPERATION, ex.message ?: "Invalid operation.", opId)
                    return
                }
            if (transformed == null) {
                reject(session, EditorErrorCode.INVALID_REVISION, "Revision $revision is too old.", opId)
                return
            }
            if (transformed.baseLength != room.document.text.length) {
                reject(session, EditorErrorCode.INVALID_OPERATION, "The operation does not match the document.", opId)
                return
            }

            val text = transformed.apply(room.document.text)
            if (text.length > editorSettings.maxDocumentLength) {
                reject(
                    session,
                    EditorErrorCode.DOCUMENT_TOO_LARGE,
                    "The document may contain at most ${editorSettings.maxDocumentLength} characters.",
                    opId,
                )
                return
            }

            val update =
                CodeUpdate(
                    interviewId = room.interviewId,
                    revision = room.document.revision + 1,
                    opId = opId,
                    authorId = session.client.personId,
                    operation = transformed,
                    createdAt = clock.instant(),
                )
            try {
                codeUpdateRepository.append(update)
            } catch (ex: Exception) {
                log.error("Failed to save revision {} of interview {}", update.revision, room.interviewId, ex)
                reject(session, EditorErrorCode.INTERNAL_ERROR, "The operation could not be saved.", opId)
                return
            }

            room.append(update, text)
            session.connection.send(EditorEvent.Ack(opId, update.revision))
            room.broadcast(update.toEvent(), except = session)
        }
    }

    fun resync(
        session: EditorSession,
        revision: Int,
    ) {
        val room = session.room
        room.lock.withLock {
            if (room.closed || !room.isConnected(session)) {
                return
            }
            if (revision < 0 || revision > room.document.revision) {
                reject(session, EditorErrorCode.INVALID_REVISION, "Unknown revision $revision.", null)
                return
            }

            val operations = operationsAfter(room, revision)
            if (operations == null) {
                session.connection.send(EditorEvent.Reset(room.document.revision, room.document.text))
                return
            }
            session.connection.send(EditorEvent.Operations(operations.map { it.toEvent() }))
        }
    }

    fun moveCursor(
        session: EditorSession,
        revision: Int,
        ranges: List<SelectionRange>,
    ) {
        val room = session.room
        room.lock.withLock {
            if (room.closed || !room.isConnected(session)) {
                return
            }
            val personId = session.client.personId
            if (personId == null) {
                session.connection.send(EditorEvent.Error(EditorErrorCode.FORBIDDEN, "The recorder has no cursor."))
                return
            }
            if (revision < 0 || revision > room.document.revision) {
                session.connection.send(EditorEvent.Error(EditorErrorCode.INVALID_REVISION, "Unknown revision $revision."))
                return
            }

            val later = room.operationsAfter(revision)
            if (later != null) {
                val length = room.document.text.length
                room.cursors[personId] =
                    RoomCursor(
                        personId = personId,
                        revision = room.document.revision,
                        ranges =
                            ranges.map { range ->
                                SelectionRange(
                                    anchor = later.transformIndex(range.anchor).coerceIn(0, length),
                                    head = later.transformIndex(range.head).coerceIn(0, length),
                                )
                            },
                    )
            }

            room.broadcast(EditorEvent.CursorMoved(personId, revision, ranges), except = session)
        }
    }

    fun changeLanguage(
        session: EditorSession,
        languageId: LanguageId,
    ) {
        val room = session.room
        room.lock.withLock {
            if (room.closed || !room.isConnected(session)) {
                return
            }
            val personId = session.client.personId
            if (personId == null || session.client.role != EditorRole.INTERVIEWER) {
                session.connection.send(
                    EditorEvent.Error(EditorErrorCode.FORBIDDEN, "Only the team lead who conducts the interview may change the language."),
                )
                return
            }
            if (!languageRepository.existsById(languageId)) {
                session.connection.send(EditorEvent.Error(EditorErrorCode.UNKNOWN_LANGUAGE, "Language $languageId not found."))
                return
            }

            interviewRepository.updateLanguage(room.interviewId, languageId)
            room.languageId = languageId
            room.broadcast(EditorEvent.LanguageChanged(personId, languageId))
        }
    }

    fun closeRoom(
        interviewId: InterviewId,
        reason: RoomCloseReason,
    ): String? {
        val room = rooms.remove(interviewId) ?: return null
        room.lock.withLock {
            room.closed = true
            room.evicted = true

            val sessions = room.connections.values.toList()
            room.connections.clear()
            sessions.forEach {
                it.connection.send(EditorEvent.Closed(EditorClosedReason.valueOf(reason.name)))
                it.connection.close(EditorCloseCode.ROOM_CLOSED)
            }
            return room.document.text
        }
    }

    fun removeParticipant(
        interviewId: InterviewId,
        personId: PersonId,
    ) {
        val room = rooms[interviewId] ?: return
        room.lock.withLock {
            room.members.remove(personId)
            room.cursors.remove(personId)

            val session = room.connections.remove(personId.toString()) ?: return
            session.connection.send(EditorEvent.Closed(EditorClosedReason.REMOVED))
            session.connection.close(EditorCloseCode.REMOVED)
            room.broadcast(EditorEvent.ParticipantLeft(personId))
        }
    }

    fun notifyParticipantInvited(
        interviewId: InterviewId,
        person: Person,
        role: ParticipantRole,
    ) = withRoom(interviewId) { room ->
        room.members[person.id] = RoomMember(person.id, person.name, role)
        room.broadcast(EditorEvent.ParticipantJoined(person.id, person.name, role))
    }

    fun notifyParticipantMissing(
        interviewId: InterviewId,
        personId: PersonId,
    ) = withRoom(interviewId) { room ->
        room.broadcast(EditorEvent.ParticipantMissing(personId))
    }

    fun notifyRecordingStatus(
        interviewId: InterviewId,
        status: RecordingStatus,
    ) = withRoom(interviewId) { room ->
        room.recordingStatus = status
        room.broadcast(EditorEvent.RecordingStatusChanged(status))
    }

    fun notifyExtended(
        interviewId: InterviewId,
        endsAt: Instant,
        minutes: Int,
        remainingMinutes: Int,
    ) = withRoom(interviewId) { room ->
        room.endsAt = endsAt
        room.endingNotified = false
        room.broadcast(EditorEvent.SessionExtended(endsAt, minutes, remainingMinutes))
    }

    fun notifyEndingSessions(notice: Duration) {
        val now = clock.instant()
        rooms.values.forEach { room ->
            room.lock.withLock {
                if (!room.closed && !room.endingNotified && !now.isBefore(room.endsAt.minus(notice))) {
                    room.endingNotified = true
                    room.broadcast(EditorEvent.SessionEnding(room.endsAt))
                }
            }
        }
    }

    fun closeIdleConnections() {
        val deadline = clock.instant().minus(editorSettings.idleTimeout)
        rooms.values.forEach { room ->
            val idle = room.lock.withLock { room.connections.values.filter { it.connection.lastActivityAt.isBefore(deadline) } }
            idle.forEach { it.connection.close(EditorCloseCode.IDLE) }
        }
    }

    private fun withRoom(
        interviewId: InterviewId,
        action: (EditorRoom) -> Unit,
    ) {
        val room = rooms[interviewId] ?: return
        room.lock.withLock {
            if (!room.closed) {
                action(room)
            }
        }
    }

    private fun loadRoom(interviewId: InterviewId): EditorRoom {
        val interview =
            interviewRepository.findById(interviewId)
                ?: throw InterviewNotFoundException()

        val now = clock.instant()
        if (!isOpen(interview, now)) {
            throw InterviewRoomClosedException()
        }
        val opensAt = interview.scheduledStart.minus(liveCodingSettings.roomOpensBefore)
        if (now.isBefore(opensAt)) {
            throw InterviewRoomNotOpenException(opensAt)
        }

        val participants = interviewParticipantRepository.findByInterviewId(interviewId)
        val persons = personRepository.findAllByIds(participants.map { it.personId }).associateBy { it.id }

        return EditorRoom(
            interviewId = interviewId,
            updates = codeUpdateRepository.findAll(interviewId),
            members =
                participants.mapNotNull { participant ->
                    persons[participant.personId]?.let { RoomMember(it.id, it.name, participant.role) }
                },
            languageId = interview.languageId,
            endsAt = interview.scheduledEnd,
            recordingStatus = interview.recordingStatus,
            historyTailSize = editorSettings.historyTailSize,
        )
    }

    private fun isOpen(
        interview: Interview?,
        now: Instant,
    ): Boolean =
        interview != null &&
            interview.status == InterviewStatus.SCHEDULED &&
            interview.endedAt == null &&
            now.isBefore(interview.scheduledEnd)

    private fun resolveClient(
        room: EditorRoom,
        principal: EditorPrincipal,
    ): EditorClient =
        when (principal) {
            is EditorPrincipal.Participant -> {
                val member =
                    room.members[principal.personId]
                        ?: throw AccessDeniedException("Access is denied. Only the participants of the interview may connect.")
                EditorClient(member.personId, EditorRole.of(member.role))
            }

            is EditorPrincipal.Recorder -> {
                if (principal.interviewId != room.interviewId) {
                    throw AccessDeniedException("Access is denied. The recorder token belongs to another interview.")
                }
                EditorClient(null, EditorRole.RECORDER)
            }
        }

    private fun operationsAfter(
        room: EditorRoom,
        revision: Int,
    ): List<CodeUpdate>? {
        room.operationsAfter(revision)?.let { return it }
        if (room.document.revision - revision > editorSettings.maxResyncOperations) {
            return null
        }
        return codeUpdateRepository.findAfter(room.interviewId, revision)
    }

    private fun transform(
        room: EditorRoom,
        operation: TextOperation,
        revision: Int,
    ): TextOperation? =
        operationsAfter(room, revision)?.fold(operation) { transformed, applied ->
            TextOperation.transform(transformed, applied.operation).first
        }

    private fun reject(
        session: EditorSession,
        code: EditorErrorCode,
        message: String,
        opId: OperationId?,
    ) {
        val document = session.room.document
        session.connection.send(EditorEvent.Error(code, message, opId))
        session.connection.send(EditorEvent.Reset(document.revision, document.text))
    }

    private fun List<CodeUpdate>.transformIndex(index: Int): Int =
        fold(index) { transformed, update -> update.operation.transformIndex(transformed) }

    private fun CodeUpdate.toEvent(): EditorEvent.Operation =
        EditorEvent.Operation(
            revision = revision,
            opId = opId,
            operation = operation,
            authorId = authorId,
        )
}
