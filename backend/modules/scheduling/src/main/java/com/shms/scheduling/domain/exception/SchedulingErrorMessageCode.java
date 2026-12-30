package com.shms.scheduling.domain.exception;

/**
 * Exception message keys for the Scheduling bounded context.
 */
public final class SchedulingErrorMessageCode {

    private SchedulingErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "scheduling.error.not_found";
    public static final String INVALID_TIME = "scheduling.error.invalid_time";
    public static final String ROOM_CONFLICT = "scheduling.error.room_conflict";
    public static final String INVALID_STATE = "scheduling.error.invalid_state";
    public static final String STAFF_ALREADY_ASSIGNED = "scheduling.error.staff_already_assigned";
}
