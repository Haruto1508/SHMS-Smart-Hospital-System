package com.shms.diagnostic.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum DiagnosticErrorCode implements ErrorCode {

    ORDER_NOT_FOUND("DIAGNOSTIC_ORDER_NOT_FOUND", "diagnostic.error.order_not_found", HttpStatus.NOT_FOUND),
    PAYMENT_REQUIRED("DIAGNOSTIC_PAYMENT_REQUIRED", "diagnostic.error.payment_required", HttpStatus.CONFLICT),
    RESULT_NOT_FOUND("DIAGNOSTIC_RESULT_NOT_FOUND", "diagnostic.error.result_not_found", HttpStatus.NOT_FOUND),
    INVALID_STATE("DIAGNOSTIC_INVALID_STATE", "diagnostic.error.invalid_state", HttpStatus.CONFLICT),
    DUPLICATE_ORDER("DIAGNOSTIC_ORDER_DUPLICATED", "diagnostic.error.duplicate_order", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
