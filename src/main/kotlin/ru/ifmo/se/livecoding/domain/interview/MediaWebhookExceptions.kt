package ru.ifmo.se.livecoding.domain.interview

import ru.ifmo.se.livecoding.domain.common.DomainBadRequestException
import ru.ifmo.se.livecoding.domain.common.DomainUnauthorizedException

class MediaWebhookSignatureException(
    message: String = "The signature of the webhook is missing or invalid.",
) : DomainUnauthorizedException(message)

class MediaWebhookBadRequestException(
    message: String = "The webhook can not be parsed.",
) : DomainBadRequestException(message)
