package ru.ifmo.se.livecoding.infrastructure.postgres.recruitment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "application")
class ApplicationEntity(
    @Id
    @Column(name = "application_id")
    override var id: UUID,
    var candidateId: UUID,
    var vacancyId: UUID,
) : BasicEntity()
