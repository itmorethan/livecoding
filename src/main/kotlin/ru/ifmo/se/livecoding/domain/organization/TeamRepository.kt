package ru.ifmo.se.livecoding.domain.organization

interface TeamRepository {
    fun findById(id: TeamId): Team?
}
