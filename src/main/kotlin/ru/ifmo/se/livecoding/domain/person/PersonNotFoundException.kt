package ru.ifmo.se.livecoding.domain.person

import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException

class PersonNotFoundException(
    message: String = "Person not found.",
) : DomainNotFoundException(message)
