package ru.ifmo.se.livecoding.infrastructure.postgres.vacancy

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaVacancyRepository : JpaRepository<VacancyEntity, UUID>
