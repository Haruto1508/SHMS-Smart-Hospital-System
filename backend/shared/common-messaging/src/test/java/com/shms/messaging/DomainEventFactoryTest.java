package com.shms.messaging;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DomainEventFactoryTest {

    @Test
    void createAndSerialize_shouldProduceValidJsonEnvelope() {
        var envelope = DomainEventFactory.create(
                "Appointment", "apt-1", "AppointmentConfirmed", 1, "corr-1", Map.of("bookingCode", "APT-001"));

        assertNotNull(envelope.getEventId());
        assertEquals("AppointmentConfirmed", envelope.getEventType());
        String json = EventJsonSerializer.toJson(envelope);
        assertTrue(json.contains("APT-001"));
    }
}
