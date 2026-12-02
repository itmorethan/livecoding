package ru.ifmo.se.livecoding.domain.editor

data class EditorDocument(
    val text: String,
    val revision: Int,
) {
    companion object {
        val EMPTY = EditorDocument(text = "", revision = 0)

        fun replay(updates: List<CodeUpdate>): EditorDocument =
            updates
                .sortedBy { it.revision }
                .fold(EMPTY) { document, update ->
                    EditorDocument(
                        text = update.operation.apply(document.text),
                        revision = update.revision,
                    )
                }
    }
}
