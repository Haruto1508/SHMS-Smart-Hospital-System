package com.shms.pharmacy.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the pharmacy module mapped to {@link PharmacyErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum PharmacyErrorCode implements ErrorCode {

    BATCH_NOT_FOUND("MEDICATION_NOT_FOUND", PharmacyErrorMessageCode.BATCH_NOT_FOUND, HttpStatus.NOT_FOUND),
    BATCH_EXPIRED("MEDICATION_EXPIRED", PharmacyErrorMessageCode.BATCH_EXPIRED, HttpStatus.CONFLICT),
    BATCH_RECALLED("MEDICATION_RECALLED", PharmacyErrorMessageCode.BATCH_RECALLED, HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK("MEDICATION_INSUFFICIENT_STOCK", PharmacyErrorMessageCode.INSUFFICIENT_STOCK, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}