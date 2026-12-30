package com.shms.clinical.domain.i18n;

/**
 * Frontend notification message codes for the Clinical bounded context.
 */
public final class ClinicalResponseMessageCode {

    private ClinicalResponseMessageCode() {
        // Constants holder
    }

    public static final String VISIT_CREATED = "clinical.visit.created";
    public static final String ENCOUNTER_STARTED = "clinical.encounter.started";
    public static final String ENCOUNTER_COMPLETED = "clinical.encounter.completed";
    public static final String VITALS_RECORDED = "clinical.vitals.recorded";
    public static final String SERVICE_REQUEST_CREATED = "clinical.service_request.created";
    public static final String PRESCRIPTION_DRAFTED = "clinical.prescription.drafted";
    public static final String PRESCRIPTION_SIGNED = "clinical.prescription.signed";
}
