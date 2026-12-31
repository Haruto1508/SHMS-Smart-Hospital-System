package com.shms.diagnostic.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the diagnostic module mapped to {@link DiagnosticErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum DiagnosticErrorCode implements ErrorCode {

    ORDER_NOT_FOUND("DIAGNOSTIC_ORDER_NOT_FOUND", DiagnosticErrorMessageCode.ORDER_NOT_FOUND, HttpStatus.NOT_FOUND),
    PAYMENT_REQUIRED("DIAGNOSTIC_PAYMENT_REQUIRED", DiagnosticErrorMessageCode.PAYMENT_REQUIRED, HttpStatus.CONFLICT),
    RESULT_NOT_FOUND("DIAGNOSTIC_RESULT_NOT_FOUND", DiagnosticErrorMessageCode.RESULT_NOT_FOUND, HttpStatus.NOT_FOUND),
    INVALID_STATE("DIAGNOSTIC_INVALID_STATE", DiagnosticErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT),
    DUPLICATE_ORDER("DIAGNOSTIC_ORDER_DUPLICATED", DiagnosticErrorMessageCode.DUPLICATE_ORDER, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}