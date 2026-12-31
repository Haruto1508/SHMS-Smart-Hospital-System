package com.shms.hr.domain.exception;

/**
 * Centralized exception message keys for the hr module.
 */
public final class HrErrorMessageCode {

    private HrErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "hr.error.not_found";
    public static final String INVALID_DATES = "hr.error.invalid_dates";
    public static final String INVALID_STATE = "hr.error.invalid_state";
    public static final String DUPLICATE_PERIOD = "hr.error.duplicate_period";
}