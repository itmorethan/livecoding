package ru.ifmo.se.livecoding.infrastructure.postgres.person

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.domain.person.PersonRole
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "person")
class PersonEntity(
    @Id
    @Column(name = "person_id")
    override var id: UUID,
    var name: String,
    var email: String,
    @Enumerated(EnumType.STRING)
    var role: PersonRole,
    var companyId: UUID?,
    var teamId: UUID?,
) : BasicEntity()
