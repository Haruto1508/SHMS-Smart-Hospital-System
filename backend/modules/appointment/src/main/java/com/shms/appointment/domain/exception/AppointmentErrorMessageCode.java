package com.shms.appointment.domain.exception;

/**
 * Exception message keys for the Appointment bounded context.
 */
public final class AppointmentErrorMessageCode {

    private AppointmentErrorMessageCode() {
        // Constants holder
    }

    public static final String SLOT_NOT_FOUND = "appointment.error.slot_not_found";
    public static final String SLOT_FULL = "appointment.error.slot_full";
    public static final String SLOT_IN_PAST = "appointment.error.slot_in_past";
    public static final String HOLD_NOT_FOUND = "appointment.error.hold_not_found";
    public static final String HOLD_EXPIRED = "appointment.error.hold_expired";
    public static final String NOT_FOUND = "appointment.error.not_found";
    public static final String INVALID_STATE = "appointment.error.invalid_state";
}
