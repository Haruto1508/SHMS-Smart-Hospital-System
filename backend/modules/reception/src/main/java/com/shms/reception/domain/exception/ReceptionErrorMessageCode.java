package com.shms.reception.domain.exception;

/**
 * Exception message keys for the Reception & Queue bounded context.
 */
public final class ReceptionErrorMessageCode {

    private ReceptionErrorMessageCode() {
        // Constants holder
    }

    public static final String DUPLICATE_CHECKIN = "reception.error.duplicate_checkin";
    public static final String TICKET_NOT_FOUND = "reception.error.ticket_not_found";
    public static final String INVALID_STATE = "reception.error.invalid_state";
    public static final String RECALL_LIMIT = "reception.error.recall_limit_exceeded";
}
