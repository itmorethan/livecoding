package ru.ifmo.se.livecoding.infrastructure.postgres.organization

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "team")
class TeamEntity(
    @Id
    @Column(name = "team_id")
    override var id: UUID,
    var teamleadId: UUID,
    var name: String,
    var companyId: UUID,
) : BasicEntity()
