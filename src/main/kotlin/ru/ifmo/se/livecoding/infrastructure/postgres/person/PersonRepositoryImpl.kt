package ru.ifmo.se.livecoding.infrastructure.postgres.person

import org.springframework.stereotype.Repository
import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.person.PersonRepository

@Repository
class PersonRepositoryImpl(
    private val repo: JpaPersonRepository,
    private val mapper: PersonEntityMapper,
) : PersonRepository {
    override fun findById(id: PersonId): Person? = repo.findById(id.value).map(mapper::toDomain).orElse(null)

    override fun findAllByIds(ids: Collection<PersonId>): List<Person> {
        if (ids.isEmpty()) {
            return emptyList()
        }
        return repo.findAllById(ids.map { it.value }).map(mapper::toDomain)
    }
}
