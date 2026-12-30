package com.shms.appointment.domain.i18n;

/**
 * Frontend notification message codes for the Appointment bounded context.
 */
public final class AppointmentResponseMessageCode {

    private AppointmentResponseMessageCode() {
        // Constants holder
    }

    public static final String SLOTS_LIST = "appointment.slots.list";
    public static final String HOLD_CREATED = "appointment.hold.created";
    public static final String CONFIRMED = "appointment.confirmed";
    public static final String RESCHEDULED = "appointment.rescheduled";
    public static final String CANCELLED = "appointment.cancelled";
}
