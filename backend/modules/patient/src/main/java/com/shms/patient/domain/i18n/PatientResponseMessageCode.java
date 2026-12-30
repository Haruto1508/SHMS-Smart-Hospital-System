package com.shms.patient.domain.i18n;

/**
 * Frontend notification message codes for the Patient bounded context.
 */
public final class PatientResponseMessageCode {

    private PatientResponseMessageCode() {
        // Constants holder
    }

    public static final String CREATED = "patient.created";
    public static final String FOUND = "patient.found";
    public static final String LIST_RETRIEVED = "patient.list.retrieved";
    public static final String ACCOUNT_LINKED = "patient.account.linked";
    public static final String GUARDIAN_ADDED = "patient.guardian.added";
}
