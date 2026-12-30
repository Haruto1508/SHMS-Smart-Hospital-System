package com.shms.billing.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum BillingErrorCode implements ErrorCode {
    INVOICE_NOT_FOUND("INVOICE_NOT_FOUND", "billing.error.invoice_not_found", HttpStatus.NOT_FOUND),
    INVOICE_ALREADY_PAID("INVOICE_ALREADY_PAID", "billing.error.invoice_already_paid", HttpStatus.CONFLICT),
    INVALID_PAYMENT_AMOUNT("BILLING_INVALID_AMOUNT", "billing.error.invalid_amount", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
