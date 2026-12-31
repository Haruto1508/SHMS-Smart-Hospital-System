package com.shms.hr.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the hr module mapped to {@link HrErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum HrErrorCode implements ErrorCode {

    NOT_FOUND("HR_NOT_FOUND", HrErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_DATES("HR_INVALID_LEAVE_DATES", HrErrorMessageCode.INVALID_DATES, HttpStatus.BAD_REQUEST),
    INVALID_STATE("HR_INVALID_STATE", HrErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT),
    DUPLICATE_PERIOD("HR_DUPLICATE_PAYROLL_PERIOD", HrErrorMessageCode.DUPLICATE_PERIOD, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}