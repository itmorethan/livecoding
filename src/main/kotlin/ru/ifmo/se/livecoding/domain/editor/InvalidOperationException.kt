package ru.ifmo.se.livecoding.domain.editor

import ru.ifmo.se.livecoding.domain.common.DomainBadRequestException

class InvalidOperationException(
    message: String = "The operation can not be applied.",
) : DomainBadRequestException(message)
