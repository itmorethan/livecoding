package ru.ifmo.se.livecoding.presentation.common

import ru.ifmo.se.livecoding.domain.person.Person
import ru.ifmo.se.livecoding.domain.person.PersonRole
import java.util.UUID

data class PersonSummaryResponse(
    val id: UUID,
    val name: String,
    val role: PersonRole,
)

fun Person.toSummaryResponse(): PersonSummaryResponse =
    PersonSummaryResponse(
        id = id.value,
        name = name,
        role = role,
    )
