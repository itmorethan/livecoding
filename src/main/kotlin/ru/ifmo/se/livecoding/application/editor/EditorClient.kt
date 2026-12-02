package ru.ifmo.se.livecoding.application.editor

import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.interview.ParticipantRole
import ru.ifmo.se.livecoding.domain.person.PersonId

sealed interface EditorPrincipal {
    data class Participant(
        val personId: PersonId,
    ) : EditorPrincipal

    data class Recorder(
        val interviewId: InterviewId,
    ) : EditorPrincipal
}

enum class EditorRole {
    CANDIDATE,
    INTERVIEWER,
    MEMBER,
    RECORDER,
    ;

    companion object {
        fun of(role: ParticipantRole): EditorRole =
            when (role) {
                ParticipantRole.CANDIDATE -> CANDIDATE
                ParticipantRole.INTERVIEWER -> INTERVIEWER
                ParticipantRole.MEMBER -> MEMBER
            }
    }
}

data class EditorClient(
    val personId: PersonId?,
    val role: EditorRole,
) {
    val readOnly: Boolean
        get() = role == EditorRole.RECORDER

    val key: String
        get() = personId?.toString() ?: RECORDER_KEY

    private companion object {
        private const val RECORDER_KEY = "recorder"
    }
}
