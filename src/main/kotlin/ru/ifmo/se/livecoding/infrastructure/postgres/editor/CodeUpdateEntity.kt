package ru.ifmo.se.livecoding.infrastructure.postgres.editor

import jakarta.persistence.Column
import jakarta.persistence.EmbeddedId
import jakarta.persistence.Entity
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "interview_code_update")
class CodeUpdateEntity(
    @EmbeddedId
    var id: CodeUpdateKey,
    var opId: UUID,
    var authorId: UUID?,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var operation: String,
    var createdAt: Instant,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CodeUpdateEntity) return false
        return id == other.id
    }

    override fun hashCode(): Int = id.hashCode()
}
