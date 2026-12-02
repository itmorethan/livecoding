package ru.ifmo.se.livecoding.infrastructure.postgres.vacancy

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.Immutable
import ru.ifmo.se.livecoding.domain.vacancy.VacancyStatus
import ru.ifmo.se.livecoding.infrastructure.postgres.common.BasicEntity
import java.util.UUID

@Entity
@Immutable
@Table(name = "vacancy")
class VacancyEntity(
    @Id
    @Column(name = "vacancy_id")
    override var id: UUID,
    var title: String,
    var teamId: UUID,
    @Enumerated(EnumType.STRING)
    var status: VacancyStatus,
) : BasicEntity()
