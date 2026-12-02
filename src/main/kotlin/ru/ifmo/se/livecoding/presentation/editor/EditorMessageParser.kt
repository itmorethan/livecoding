package ru.ifmo.se.livecoding.presentation.editor

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.SelectionRange
import ru.ifmo.se.livecoding.domain.language.LanguageId
import tools.jackson.databind.JsonNode
import tools.jackson.databind.ObjectMapper

@Component
class EditorMessageParser(
    private val objectMapper: ObjectMapper,
) {
    fun parse(payload: String): EditorClientMessage {
        val node =
            try {
                objectMapper.readTree(payload)
            } catch (_: Exception) {
                throw EditorMessageException("The message is not a valid JSON.")
            }
        if (node == null || !node.isObject) {
            throw EditorMessageException("The message must be a JSON object.")
        }

        val type = node.get("type")?.takeIf { it.isString }?.asString()
        return when (type) {
            "editor.op" -> parseOperation(node)
            "editor.resync" -> EditorClientMessage.Resync(revision(node))
            "cursor.update" -> EditorClientMessage.CursorUpdate(revision(node), ranges(node))
            "editor.language" -> EditorClientMessage.Language(languageId(node))
            "ping" -> EditorClientMessage.Ping
            null -> throw EditorMessageException("The message has no type.")
            else -> throw EditorMessageException("Unknown message type '$type'.")
        }
    }

    private fun parseOperation(node: JsonNode): EditorClientMessage.Op {
        val opId =
            node
                .get("opId")
                ?.takeIf { it.isString }
                ?.asString()
                ?.let(OperationId::fromOrNull)
                ?: throw EditorMessageException("The opId must be a UUID.")

        val operation = node.get("operation")
        if (operation == null || !operation.isArray || operation.isEmpty) {
            throw EditorMessageException("The operation must be a non-empty array.", opId)
        }

        val components =
            operation.values().map { component ->
                when {
                    component.isIntegralNumber && component.canConvertToInt() && component.intValue() != 0 -> {
                        component.intValue()
                    }

                    component.isString && component.asString().isNotEmpty() -> {
                        component.asString()
                    }

                    else -> {
                        throw EditorMessageException("The operation may contain only non-zero integers and non-empty strings.", opId)
                    }
                }
            }

        return EditorClientMessage.Op(
            revision = revision(node, opId),
            opId = opId,
            operation = components,
        )
    }

    private fun revision(
        node: JsonNode,
        opId: OperationId? = null,
    ): Int = nonNegativeInt(node.get("revision"), "revision", opId)

    private fun ranges(node: JsonNode): List<SelectionRange> {
        val ranges = node.get("ranges")
        if (ranges == null || !ranges.isArray || ranges.isEmpty || ranges.size() > MAX_RANGES) {
            throw EditorMessageException("The ranges must be an array of 1 to $MAX_RANGES items.")
        }
        return ranges.values().map {
            if (!it.isObject) {
                throw EditorMessageException("A range must be an object.")
            }
            SelectionRange(
                anchor = nonNegativeInt(it.get("anchor"), "anchor"),
                head = nonNegativeInt(it.get("head"), "head"),
            )
        }
    }

    private fun languageId(node: JsonNode): LanguageId =
        node
            .get("languageId")
            ?.takeIf { it.isString }
            ?.asString()
            ?.let(LanguageId::fromOrNull)
            ?: throw EditorMessageException("The languageId must be a UUID.")

    private fun nonNegativeInt(
        node: JsonNode?,
        name: String,
        opId: OperationId? = null,
    ): Int {
        if (node == null || !node.isIntegralNumber || !node.canConvertToInt() || node.intValue() < 0) {
            throw EditorMessageException("The $name must be a non-negative integer.", opId)
        }
        return node.intValue()
    }

    private companion object {
        private const val MAX_RANGES = 32
    }
}
