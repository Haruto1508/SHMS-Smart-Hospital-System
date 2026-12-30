package com.shms.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Contract for domain and system error codes backed by i18n message keys.
 */
public interface ErrorCode {

    /** Stable machine-readable error code (e.g., APPOINTMENT_SLOT_FULL). */
    String getCode();

    /** Message key resolved via MessageSource. */
    String getMessageKey();

    /** Corresponding HTTP status returned to the caller. */
    HttpStatus getHttpStatus();
}
