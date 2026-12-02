package ru.ifmo.se.livecoding.domain.language

interface LanguageRepository {
    fun existsById(id: LanguageId): Boolean
}
