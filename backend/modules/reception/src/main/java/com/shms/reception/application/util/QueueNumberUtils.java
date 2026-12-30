package com.shms.reception.application.util;

import java.util.Locale;

/**
 * Utility helpers for formatting human-readable queue ticket numbers.
 */
public final class QueueNumberUtils {

    private QueueNumberUtils() {
        // Utility class
    }

    /**
     * Formats a queue number with prefix and 3-digit zero-padded sequence (e.g., {@code A-001}).
     */
    public static String formatTicketNumber(String prefix, long sequence) {
        String safePrefix = (prefix == null || prefix.isBlank()) ? "Q" : prefix.trim().toUpperCase(Locale.ROOT);
        return String.format("%s-%03d", safePrefix, sequence);
    }
}
