package com.shms.pharmacy.application.util;

import com.shms.pharmacy.domain.model.MedicationBatch;

import java.time.LocalDate;

/**
 * Safety utility enforcing medication batch expiry, recall, and stock rules.
 */
public final class BatchEligibilityUtils {

    private BatchEligibilityUtils() {
        // Utility class
    }

    public static boolean isExpired(MedicationBatch batch, LocalDate today) {
        return !batch.getExpiryDate().isAfter(today);
    }

    public static boolean canReserve(MedicationBatch batch, int qty, LocalDate today) {
        return !batch.isRecalled()
                && !isExpired(batch, today)
                && qty > 0
                && batch.availableQty() >= qty;
    }
}
