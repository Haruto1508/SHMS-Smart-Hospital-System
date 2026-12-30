package com.shms.appointment.application.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Utility helpers for generating appointment booking codes and opaque QR check-in tokens.
 * QR tokens intentionally contain zero patient or medical PII.
 */
public final class AppointmentCodeUtils {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private AppointmentCodeUtils() {
        // Utility class
    }

    public static String generateBookingCode(Instant now) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 6).toUpperCase(Locale.ROOT);
        return "APT-" + DATE_FORMAT.format(now) + "-" + suffix;
    }

    public static String generateOpaqueQrToken() {
        return "qr_" + UUID.randomUUID().toString().replace("-", "");
    }
}
