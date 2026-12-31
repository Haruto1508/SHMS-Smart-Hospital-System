package com.shms.pharmacy.domain.exception;

/**
 * Centralized exception message keys for the pharmacy module.
 */
public final class PharmacyErrorMessageCode {

    private PharmacyErrorMessageCode() {
        // Constants holder
    }

    public static final String BATCH_NOT_FOUND = "pharmacy.error.batch_not_found";
    public static final String BATCH_EXPIRED = "pharmacy.error.expired";
    public static final String BATCH_RECALLED = "pharmacy.error.recalled";
    public static final String INSUFFICIENT_STOCK = "pharmacy.error.insufficient_stock";
}