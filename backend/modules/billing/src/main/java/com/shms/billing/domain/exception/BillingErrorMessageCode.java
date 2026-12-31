package com.shms.billing.domain.exception;

/**
 * Centralized exception message keys for the billing module.
 */
public final class BillingErrorMessageCode {

    private BillingErrorMessageCode() {
        // Constants holder
    }

    public static final String INVOICE_NOT_FOUND = "billing.error.invoice_not_found";
    public static final String INVOICE_ALREADY_PAID = "billing.error.invoice_already_paid";
    public static final String INVALID_PAYMENT_AMOUNT = "billing.error.invalid_amount";
}