package ru.ifmo.se.livecoding.infrastructure.postgres.person

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaPersonRepository : JpaRepository<PersonEntity, UUID>
