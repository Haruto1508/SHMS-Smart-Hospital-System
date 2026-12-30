package com.shms.events;

/**
 * Centralized Kafka topic name constants following {@code shms.<domain>.<channel>.v1}.
 */
public final class KafkaTopics {

    private KafkaTopics() {
        // Constants holder
    }

    public static final String APPOINTMENT_EVENTS = "shms.appointment.events.v1";
    public static final String RECEPTION_EVENTS = "shms.reception.events.v1";
    public static final String CLINICAL_EVENTS = "shms.clinical.events.v1";
    public static final String DIAGNOSTIC_EVENTS = "shms.diagnostic.events.v1";
    public static final String WORKFLOW_EVENTS = "shms.workflow.events.v1";
    public static final String BILLING_EVENTS = "shms.billing.events.v1";
    public static final String PHARMACY_EVENTS = "shms.pharmacy.events.v1";
    public static final String SCHEDULING_EVENTS = "shms.scheduling.events.v1";
}
