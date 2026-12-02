package ru.ifmo.se.livecoding.presentation.editor

import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.SelectionRange
import ru.ifmo.se.livecoding.domain.language.LanguageId

sealed interface EditorClientMessage {
    data class Op(
        val revision: Int,
        val opId: OperationId,
        val operation: List<Any>,
    ) : EditorClientMessage

    data class Resync(
        val revision: Int,
    ) : EditorClientMessage

    data class CursorUpdate(
        val revision: Int,
        val ranges: List<SelectionRange>,
    ) : EditorClientMessage

    data class Language(
        val languageId: LanguageId,
    ) : EditorClientMessage

    data object Ping : EditorClientMessage
}

class EditorMessageException(
    message: String,
    val opId: OperationId? = null,
) : RuntimeException(message)
