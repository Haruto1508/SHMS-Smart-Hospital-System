package com.shms.clinical.domain.exception;

/**
 * Exception message keys for the Clinical bounded context.
 */
public final class ClinicalErrorMessageCode {

    private ClinicalErrorMessageCode() {
        // Constants holder
    }

    public static final String VISIT_NOT_FOUND = "clinical.error.visit_not_found";
    public static final String DUPLICATE_VISIT = "clinical.error.duplicate_visit";
    public static final String ENCOUNTER_NOT_FOUND = "clinical.error.encounter_not_found";
    public static final String ENCOUNTER_INVALID_STATE = "clinical.error.encounter_invalid_state";
    public static final String PRESCRIPTION_NOT_FOUND = "clinical.error.prescription_not_found";
    public static final String PRESCRIPTION_ALREADY_SIGNED = "clinical.error.prescription_already_signed";
}
