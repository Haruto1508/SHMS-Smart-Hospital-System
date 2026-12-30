package com.shms.appointment.application.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppointmentCodeUtilsTest {

    @Test
    void generateBookingCode_shouldUseExpectedPrefix() {
        String code = AppointmentCodeUtils.generateBookingCode(Instant.parse("2026-12-29T10:00:00Z"));
        assertTrue(code.startsWith("APT-20261229-"));
    }

    @Test
    void generateOpaqueQrToken_shouldBeOpaqueWithoutPii() {
        String token = AppointmentCodeUtils.generateOpaqueQrToken();
        assertTrue(token.startsWith("qr_"));
        assertFalse(token.contains("@"));
    }
}
