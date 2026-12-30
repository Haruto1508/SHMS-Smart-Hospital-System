package com.shms.patient.domain.exception;

/**
 * Exception message keys for the Patient bounded context.
 */
public final class PatientErrorMessageCode {

    private PatientErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "patient.error.not_found";
    public static final String DUPLICATE_IDENTIFIER = "patient.error.duplicate_identifier";
    public static final String DUPLICATE_PROFILE = "patient.error.duplicate_profile";
    public static final String ACCOUNT_ALREADY_LINKED = "patient.error.account_already_linked";
    public static final String SELF_GUARDIAN = "patient.error.self_guardian";
    public static final String GUARDIAN_EXISTS = "patient.error.guardian_exists";
}
