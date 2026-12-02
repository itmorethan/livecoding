package ru.ifmo.se.livecoding.infrastructure.postgres.language

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.language.LanguageId
import ru.ifmo.se.livecoding.domain.language.LanguageRepository

@Repository
class LanguageRepositoryImpl(
    private val repo: JpaLanguageRepository,
) : LanguageRepository {
    override fun existsById(id: LanguageId): Boolean = repo.existsById(id.value)
}
