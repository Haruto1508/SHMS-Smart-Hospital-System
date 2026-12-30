package com.shms.pharmacy.application.util;

import com.shms.pharmacy.domain.model.MedicationBatch;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BatchEligibilityUtilsTest {

    @Test
    void canReserve_shouldBlockExpiredRecalledOrInsufficientBatches() {
        LocalDate today = LocalDate.of(2026, 12, 29);

        MedicationBatch valid = MedicationBatch.builder()
                .expiryDate(today.plusDays(30)).recalled(false).onHandQty(10).reservedQty(2).build();
        MedicationBatch expired = MedicationBatch.builder()
                .expiryDate(today.minusDays(1)).recalled(false).onHandQty(10).reservedQty(0).build();
        MedicationBatch recalled = MedicationBatch.builder()
                .expiryDate(today.plusDays(30)).recalled(true).onHandQty(10).reservedQty(0).build();

        assertTrue(BatchEligibilityUtils.canReserve(valid, 8, today));
        assertFalse(BatchEligibilityUtils.canReserve(valid, 9, today));
        assertFalse(BatchEligibilityUtils.canReserve(expired, 1, today));
        assertFalse(BatchEligibilityUtils.canReserve(recalled, 1, today));
    }
}
