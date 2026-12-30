package com.shms.scheduling.domain.i18n;

/**
 * Frontend notification message codes for the Scheduling bounded context.
 */
public final class SchedulingResponseMessageCode {

    private SchedulingResponseMessageCode() {
        // Constants holder
    }

    public static final String SHIFT_CREATED = "scheduling.shift.created";
    public static final String SHIFT_PUBLISHED = "scheduling.shift.published";
    public static final String STAFF_ASSIGNED = "scheduling.staff.assigned";
    public static final String ABSENCE_REPORTED = "scheduling.absence.reported";
    public static final String AVAILABILITY_LIST = "scheduling.availability.list";
}
