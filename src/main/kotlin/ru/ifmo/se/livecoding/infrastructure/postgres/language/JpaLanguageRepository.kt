package ru.ifmo.se.livecoding.infrastructure.postgres.language

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface JpaLanguageRepository : JpaRepository<LanguageEntity, UUID>
