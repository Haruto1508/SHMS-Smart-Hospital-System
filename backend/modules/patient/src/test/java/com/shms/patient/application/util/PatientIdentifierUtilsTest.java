package com.shms.patient.application.util;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Unit tests for {@link PatientIdentifierUtils}.
 */
class PatientIdentifierUtilsTest {

    @Test
    void generateMrn_shouldIncludeDatePrefixAndRandomSuffix() {
        String mrn = PatientIdentifierUtils.generateMrn(LocalDate.of(2026, 12, 29));
        assertTrue(mrn.startsWith("MRN-20261229-"));
        assertEquals(21, mrn.length());
    }

    @Test
    void normalizePhone_shouldStripNonDigits() {
        assertEquals("0901234567", PatientIdentifierUtils.normalizePhone(" 090-123 4567 "));
        assertNull(PatientIdentifierUtils.normalizePhone("   "));
    }

    @Test
    void normalizeName_shouldCollapseWhitespace() {
        assertEquals("Nguyen Van A", PatientIdentifierUtils.normalizeName("  Nguyen   Van\tA  "));
    }
}
