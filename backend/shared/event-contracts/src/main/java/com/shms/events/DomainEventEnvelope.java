package com.shms.events;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Standard envelope for every domain event published to Kafka via Transactional Outbox.
 *
 * @param <T> versioned event payload type
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DomainEventEnvelope<T> {

    /** Unique event identifier used by consumers for inbox idempotency. */
    private UUID eventId;

    /** Logical event type (e.g., AppointmentConfirmed). */
    private String eventType;

    /** Schema version number to support safe evolution. */
    private int eventVersion;

    /** UTC timestamp when the domain event occurred. */
    private Instant occurredAt;

    /** Cross-service correlation ID for distributed tracing. */
    private String correlationId;

    /** Event or command ID that triggered this event. */
    private String causationId;

    /** Aggregate type owning the state change. */
    private String aggregateType;

    /** Aggregate identifier used as Kafka partition key where ordering matters. */
    private String aggregateId;

    /** Event-specific payload. */
    private T payload;
}
