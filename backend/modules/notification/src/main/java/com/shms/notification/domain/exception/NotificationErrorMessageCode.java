package com.shms.notification.domain.exception;

/**
 * Centralized exception message keys for the notification module.
 */
public final class NotificationErrorMessageCode {

    private NotificationErrorMessageCode() {
        // Constants holder
    }

    public static final String NOT_FOUND = "notification.error.not_found";
    public static final String INVALID_STATE = "notification.error.invalid_state";
}