package ru.ifmo.se.livecoding.infrastructure.postgres.editor

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.domain.editor.CodeUpdate
import ru.ifmo.se.livecoding.domain.editor.OperationId
import ru.ifmo.se.livecoding.domain.editor.TextOperation
import ru.ifmo.se.livecoding.domain.interview.InterviewId
import ru.ifmo.se.livecoding.domain.person.PersonId
import tools.jackson.core.type.TypeReference
import tools.jackson.databind.ObjectMapper

@Component
class CodeUpdateEntityMapper(
    private val objectMapper: ObjectMapper,
) {
    fun toDomain(entity: CodeUpdateEntity): CodeUpdate =
        CodeUpdate(
            interviewId = InterviewId(entity.id.interviewId),
            revision = entity.id.revision,
            opId = OperationId(entity.opId),
            authorId = entity.authorId?.let(::PersonId),
            operation = TextOperation.fromWire(objectMapper.readValue(entity.operation, OPERATION_TYPE)),
            createdAt = entity.createdAt,
        )

    fun toEntity(update: CodeUpdate): CodeUpdateEntity =
        CodeUpdateEntity(
            id = CodeUpdateKey(update.interviewId.value, update.revision),
            opId = update.opId.value,
            authorId = update.authorId?.value,
            operation = objectMapper.writeValueAsString(update.operation.toWire()),
            createdAt = update.createdAt,
        )

    private companion object {
        private val OPERATION_TYPE = object : TypeReference<List<Any?>>() {}
    }
}
