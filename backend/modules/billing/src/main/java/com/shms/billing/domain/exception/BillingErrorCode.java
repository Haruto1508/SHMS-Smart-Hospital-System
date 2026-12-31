package com.shms.billing.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the billing module mapped to {@link BillingErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum BillingErrorCode implements ErrorCode {

    INVOICE_NOT_FOUND("INVOICE_NOT_FOUND", BillingErrorMessageCode.INVOICE_NOT_FOUND, HttpStatus.NOT_FOUND),
    INVOICE_ALREADY_PAID("INVOICE_ALREADY_PAID", BillingErrorMessageCode.INVOICE_ALREADY_PAID, HttpStatus.CONFLICT),
    INVALID_PAYMENT_AMOUNT("BILLING_INVALID_AMOUNT", BillingErrorMessageCode.INVALID_PAYMENT_AMOUNT, HttpStatus.BAD_REQUEST);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}