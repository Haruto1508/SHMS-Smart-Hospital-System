package com.shms.scheduling.application.util;

import java.time.LocalTime;

/**
 * Pure utility helpers for detecting shift time-range overlaps.
 */
public final class ShiftConflictUtils {

    private ShiftConflictUtils() {
        // Utility class
    }

    /**
     * Returns {@code true} if {@code [startA, endA)} strictly overlaps {@code [startB, endB)}.
     * Adjacent shifts where {@code endA == startB} are allowed.
     */
    public static boolean overlaps(LocalTime startA, LocalTime endA, LocalTime startB, LocalTime endB) {
        return startA.isBefore(endB) && startB.isBefore(endA);
    }

    /**
     * Validates that a shift end time is strictly after its start time.
     */
    public static boolean isValidTimeRange(LocalTime start, LocalTime end) {
        return start != null && end != null && end.isAfter(start);
    }
}
