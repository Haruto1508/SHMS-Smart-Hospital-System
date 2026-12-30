package com.shms.reception.application.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class QueueNumberUtilsTest {

    @Test
    void formatTicketNumber_shouldZeroPadAndUppercasePrefix() {
        assertEquals("A-005", QueueNumberUtils.formatTicketNumber("a", 5));
        assertEquals("Q-120", QueueNumberUtils.formatTicketNumber(null, 120));
    }
}
