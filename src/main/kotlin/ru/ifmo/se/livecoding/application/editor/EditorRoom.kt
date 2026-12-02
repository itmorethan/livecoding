package ru.ifmo.se.livecoding.application.editor

import ru.ifmo.se.livecoding.domain.editor.CodeUpdate
import ru.ifmo.se.livecoding.domain.editor.EditorDocument
import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.SelectionRange
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.interview.RecordingStatus
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.person.PersonId
import java.time.Instant
import java.util.concurrent.locks.ReentrantLock

class EditorRoom(
    val interviewId: InterviewId,
    updates: List<CodeUpdate>,
    members: List<RoomMember>,
    var languageId: LanguageId?,
    var endsAt: Instant,
    var recordingStatus: RecordingStatus,
    private val historyTailSize: Int,
) {
    val lock = ReentrantLock()

    var document: EditorDocument = EditorDocument.replay(updates)
        private set

    var closed = false
    var evicted = false
    var endingNotified = false

    val members: MutableMap<PersonId, RoomMember> = members.associateByTo(LinkedHashMap()) { it.personId }
    val connections = LinkedHashMap<String, EditorSession>()
    val cursors = LinkedHashMap<PersonId, RoomCursor>()

    private val history = ArrayDeque<CodeUpdate>()
    private val opRevisions = HashMap<OperationId, Int>()

    init {
        updates.sortedBy { it.revision }.forEach { remember(it) }
    }

    fun revisionOf(opId: OperationId): Int? = opRevisions[opId]

    fun operationsAfter(revision: Int): List<CodeUpdate>? {
        if (revision == document.revision) {
            return emptyList()
        }
        val first = history.firstOrNull() ?: return null
        if (revision < first.revision - 1) {
            return null
        }
        return history.filter { it.revision > revision }
    }

    fun append(
        update: CodeUpdate,
        text: String,
    ) {
        document = EditorDocument(text = text, revision = update.revision)
        remember(update)

        cursors.replaceAll { _, cursor ->
            cursor.copy(
                revision = update.revision,
                ranges = cursor.ranges.map { it.transform(update, text.length) },
            )
        }
    }

    fun isConnected(session: EditorSession): Boolean = connections[session.client.key] === session

    fun broadcast(
        event: EditorEvent,
        except: EditorSession? = null,
    ) {
        connections.values
            .filter { it !== except }
            .forEach { it.connection.send(event) }
    }

    fun participants(): List<RoomParticipant> =
        members.values.map {
            RoomParticipant(
                personId = it.personId,
                name = it.name,
                role = it.role,
                online = connections.containsKey(it.personId.toString()),
            )
        }

    private fun remember(update: CodeUpdate) {
        opRevisions[update.opId] = update.revision
        history.addLast(update)
        while (history.size > historyTailSize) {
            history.removeFirst()
        }
    }

    private fun SelectionRange.transform(
        update: CodeUpdate,
        length: Int,
    ): SelectionRange =
        SelectionRange(
            anchor = update.operation.transformIndex(anchor).coerceIn(0, length),
            head = update.operation.transformIndex(head).coerceIn(0, length),
        )
}

data class RoomMember(
    val personId: PersonId,
    val name: String,
    val role: ParticipantRole,
)

class EditorSession(
    val interviewId: InterviewId,
    val client: EditorClient,
    val connection: EditorConnection,
    internal val room: EditorRoom,
)
