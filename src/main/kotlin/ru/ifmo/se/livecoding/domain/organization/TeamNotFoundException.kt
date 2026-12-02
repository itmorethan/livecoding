package ru.ifmo.se.livecoding.domain.organization

import ru.ifmo.se.livecoding.domain.common.DomainNotFoundException

class TeamNotFoundException(
    message: String = "Team not found.",
) : DomainNotFoundException(message)
