package ru.ifmo.se.livecoding.infrastructure.security

import org.springframework.stereotype.Component
import ru.ifmo.se.common.security.jwt.AccessToken
import ru.ifmo.se.common.security.jwt.AuthenticatedPerson
import ru.ifmo.se.common.security.jwt.AuthenticatedPersonLoader
import ru.ifmo.se.livecoding.domain.person.PersonId
import ru.ifmo.se.livecoding.domain.person.PersonRepository

@Component
class PersonAuthenticationLoader(
    private val personRepository: PersonRepository,
) : AuthenticatedPersonLoader {
    override fun load(token: AccessToken): AuthenticatedPerson? =
        personRepository
            .findById(PersonId(token.personId))
            ?.let { AuthenticatedPerson(principal = it, role = it.role) }
}
