package com.shms.cms.domain.exception;

/**
 * Centralized exception message keys for the cms module.
 */
public final class CmsErrorMessageCode {

    private CmsErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "cms.error.not_found";
    public static final String DUPLICATE_SLUG = "cms.error.duplicate_slug";
    public static final String ALREADY_PUBLISHED = "cms.error.already_published";
}