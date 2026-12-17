package ru.ifmo.se.livecoding.infrastructure.outbox

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaEventOutboxRepository : JpaRepository<EventOutboxEntity, UUID>
