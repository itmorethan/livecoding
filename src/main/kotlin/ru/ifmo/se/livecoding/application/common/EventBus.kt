package ru.ifmo.se.livecoding.application.common

import ru.ifmo.se.livecoding.domain.common.Event

interface EventBus {
    fun publish(event: Event)

    fun publishAll(events: Iterable<Event>) = events.forEach(::publish)
}
