package ru.ifmo.se.livecoding.infrastructure.postgres.language

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "language")
class LanguageEntity(
    @Id
    @Column(name = "language_id")
    override var id: UUID,
    var name: String,
    var version: String,
) : BasicEntity()
