package com.shms.pharmacy.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum PharmacyErrorCode implements ErrorCode {
    BATCH_NOT_FOUND("MEDICATION_NOT_FOUND", "pharmacy.error.batch_not_found", HttpStatus.NOT_FOUND),
    BATCH_EXPIRED("MEDICATION_EXPIRED", "pharmacy.error.expired", HttpStatus.CONFLICT),
    BATCH_RECALLED("MEDICATION_RECALLED", "pharmacy.error.recalled", HttpStatus.CONFLICT),
    INSUFFICIENT_STOCK("MEDICATION_INSUFFICIENT_STOCK", "pharmacy.error.insufficient_stock", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
