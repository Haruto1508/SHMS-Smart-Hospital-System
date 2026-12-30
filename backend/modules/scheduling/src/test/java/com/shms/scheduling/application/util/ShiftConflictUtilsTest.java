package com.shms.scheduling.application.util;

import org.junit.jupiter.api.Test;

import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link ShiftConflictUtils}.
 */
class ShiftConflictUtilsTest {

    @Test
    void overlaps_shouldDetectIntersectingShiftsAndAllowAdjacentShifts() {
        assertTrue(ShiftConflictUtils.overlaps(
                LocalTime.of(8, 0), LocalTime.of(12, 0),
                LocalTime.of(10, 0), LocalTime.of(14, 0)));

        assertFalse(ShiftConflictUtils.overlaps(
                LocalTime.of(8, 0), LocalTime.of(12, 0),
                LocalTime.of(12, 0), LocalTime.of(16, 0)));
    }

    @Test
    void isValidTimeRange_shouldRequireEndAfterStart() {
        assertTrue(ShiftConflictUtils.isValidTimeRange(LocalTime.of(8, 0), LocalTime.of(12, 0)));
        assertFalse(ShiftConflictUtils.isValidTimeRange(LocalTime.of(12, 0), LocalTime.of(8, 0)));
        assertFalse(ShiftConflictUtils.isValidTimeRange(LocalTime.of(8, 0), LocalTime.of(8, 0)));
    }
}
