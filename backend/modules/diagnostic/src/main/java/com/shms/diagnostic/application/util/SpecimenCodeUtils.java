package com.shms.diagnostic.application.util;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * Generates unique laboratory specimen tracking codes.
 */
public final class SpecimenCodeUtils {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd").withZone(ZoneOffset.UTC);

    private SpecimenCodeUtils() {
        // Utility class
    }

    public static String generateSpecimenCode(Instant now) {
        String suffix = UUID.randomUUID().toString().replace("-", "").substring(0, 8).toUpperCase(Locale.ROOT);
        return "SPC-" + DATE_FORMAT.format(now) + "-" + suffix;
    }
}
