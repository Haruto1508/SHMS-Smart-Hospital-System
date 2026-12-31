package com.shms.notification.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the notification module mapped to {@link NotificationErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum NotificationErrorCode implements ErrorCode {

    NOT_FOUND("NOTIFICATION_NOT_FOUND", NotificationErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_STATE("NOTIFICATION_INVALID_STATE", NotificationErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}