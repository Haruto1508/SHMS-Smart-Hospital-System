package com.shms.organization.domain.exception;

/**
 * Centralized exception message keys for the organization module.
 */
public final class OrganizationErrorMessageCode {

    private OrganizationErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "org.error.not_found";
    public static final String DUPLICATE_CODE = "org.error.duplicate_code";
}