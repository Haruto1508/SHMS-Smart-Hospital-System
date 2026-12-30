package com.shms.hr.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum HrErrorCode implements ErrorCode {
    NOT_FOUND("HR_NOT_FOUND", "hr.error.not_found", HttpStatus.NOT_FOUND),
    INVALID_DATES("HR_INVALID_LEAVE_DATES", "hr.error.invalid_dates", HttpStatus.BAD_REQUEST),
    INVALID_STATE("HR_INVALID_STATE", "hr.error.invalid_state", HttpStatus.CONFLICT),
    DUPLICATE_PERIOD("HR_DUPLICATE_PAYROLL_PERIOD", "hr.error.duplicate_period", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
