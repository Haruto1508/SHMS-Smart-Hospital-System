package com.shms.diagnostic.domain.exception;

/**
 * Centralized exception message keys for the diagnostic module.
 */
public final class DiagnosticErrorMessageCode {

    private DiagnosticErrorMessageCode() {
        // Constants holder
    }

    public static final String ORDER_NOT_FOUND = "diagnostic.error.order_not_found";
    public static final String PAYMENT_REQUIRED = "diagnostic.error.payment_required";
    public static final String RESULT_NOT_FOUND = "diagnostic.error.result_not_found";
    public static final String INVALID_STATE = "diagnostic.error.invalid_state";
    public static final String DUPLICATE_ORDER = "diagnostic.error.duplicate_order";
}