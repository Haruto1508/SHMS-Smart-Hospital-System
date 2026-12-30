package com.shms.messaging;

import com.shms.events.DomainEventEnvelope;

import java.time.Instant;
import java.util.UUID;

/**
 * Factory creating standardized, versioned {@link DomainEventEnvelope} records
 * ready to persist into a service's {@code outbox_events} table.
 */
public final class DomainEventFactory {

    private DomainEventFactory() {
        // Utility class
    }

    public static <T> DomainEventEnvelope<T> create(
            String aggregateType,
            String aggregateId,
            String eventType,
            int eventVersion,
            String correlationId,
            T payload) {
        return DomainEventEnvelope.<T>builder()
                .eventId(UUID.randomUUID())
                .eventType(eventType)
                .eventVersion(eventVersion)
                .occurredAt(Instant.now())
                .correlationId(correlationId)
                .aggregateType(aggregateType)
                .aggregateId(aggregateId)
                .payload(payload)
                .build();
    }
}
