package ru.ifmo.se.livecoding.infrastructure.postgres.organization

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaTeamRepository : JpaRepository<TeamEntity, UUID>
