package com.shms.common.i18n;

/**
 * Centralized message codes returned to the frontend for user notifications
 * (success, creation, update, deletion, and informational feedback).
 * Each constant maps to an entry in {@code messages*.properties}.
 */
public final class ResponseMessageCode {

    private ResponseMessageCode() {
        // Constants holder
    }

    public static final String SUCCESS = "common.success";
    public static final String CREATED = "common.created";
    public static final String UPDATED = "common.updated";
    public static final String DELETED = "common.deleted";
    public static final String RETRIEVED = "common.retrieved";
    public static final String CONFIRMED = "common.confirmed";
    public static final String CANCELLED = "common.cancelled";
    public static final String SUBMITTED = "common.submitted";
}
