package com.shms.reception.domain.i18n;

/**
 * Frontend notification message codes for the Reception & Queue bounded context.
 */
public final class ReceptionResponseMessageCode {

    private ReceptionResponseMessageCode() {
        // Constants holder
    }

    public static final String CHECKIN_COMPLETED = "reception.checkin.completed";
    public static final String WALKIN_REGISTERED = "reception.walkin.registered";
    public static final String QUEUE_CALLED = "reception.queue.called";
    public static final String QUEUE_MISSED = "reception.queue.missed";
    public static final String QUEUE_RECALLED = "reception.queue.recalled";
    public static final String QUEUE_COMPLETED = "reception.queue.completed";
    public static final String QUEUE_DISPLAY = "reception.queue.display";
}
