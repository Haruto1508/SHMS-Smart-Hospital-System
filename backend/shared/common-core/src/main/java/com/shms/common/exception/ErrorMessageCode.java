package com.shms.common.exception;

/**
 * Centralized message keys used exclusively for exceptions and error handling.
 * Each constant maps to an entry in {@code messages*.properties} resolved by {@code MessageSource}.
 */
public final class ErrorMessageCode {

    private ErrorMessageCode() {
        // Constants holder
    }

    public static final String INTERNAL_ERROR = "common.error.internal";
    public static final String VALIDATION_FAILED = "common.error.validation";
    public static final String RESOURCE_NOT_FOUND = "common.error.not_found";
    public static final String CONFLICT = "common.error.conflict";
    public static final String FORBIDDEN = "common.error.forbidden";
    public static final String UNAUTHORIZED = "common.error.unauthorized";
    public static final String DUPLICATE_REQUEST = "common.error.duplicate_request";
    public static final String BAD_REQUEST = "common.error.bad_request";
    public static final String SERVICE_UNAVAILABLE = "common.error.service_unavailable";
}
