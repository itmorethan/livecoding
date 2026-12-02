package ru.ifmo.se.livecoding.domain.person

interface PersonRepository {
    fun findById(id: PersonId): Person?

    fun findAllByIds(ids: Collection<PersonId>): List<Person>
}
