package ru.ifmo.se.livecoding.infrastructure.outbox

import org.springframework.stereotype.Component
import ru.ifmo.se.livecoding.application.common.EventBus
import ru.ifmo.se.livecoding.domain.common.Event

@Component
class OutboxEventBus(
    private val outboxRepository: JpaEventOutboxRepository,
    private val mapper: EventOutboxEntityMapper,
) : EventBus {
    override fun publish(event: Event) {
        outboxRepository.save(mapper.toEntity(event))
    }

    override fun publishAll(events: Iterable<Event>) {
        val entities = events.map(mapper::toEntity)
        if (entities.isNotEmpty()) {
            outboxRepository.saveAll(entities)
        }
    }
}
