package com.shms.notification.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum NotificationErrorCode implements ErrorCode {
    NOT_FOUND("NOTIFICATION_NOT_FOUND", "notification.error.not_found", HttpStatus.NOT_FOUND),
    INVALID_STATE("NOTIFICATION_INVALID_STATE", "notification.error.invalid_state", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
