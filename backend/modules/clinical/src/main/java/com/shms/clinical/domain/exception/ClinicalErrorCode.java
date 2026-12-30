package com.shms.clinical.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ClinicalErrorCode implements ErrorCode {

    VISIT_NOT_FOUND("CLINICAL_VISIT_NOT_FOUND", ClinicalErrorMessageCode.VISIT_NOT_FOUND, HttpStatus.NOT_FOUND),
    DUPLICATE_VISIT("PATIENT_VISIT_ALREADY_CREATED", ClinicalErrorMessageCode.DUPLICATE_VISIT, HttpStatus.CONFLICT),
    ENCOUNTER_NOT_FOUND("ENCOUNTER_NOT_FOUND", ClinicalErrorMessageCode.ENCOUNTER_NOT_FOUND, HttpStatus.NOT_FOUND),
    ENCOUNTER_INVALID_STATE("ENCOUNTER_INVALID_STATE", ClinicalErrorMessageCode.ENCOUNTER_INVALID_STATE, HttpStatus.CONFLICT),
    PRESCRIPTION_NOT_FOUND("PRESCRIPTION_NOT_FOUND", ClinicalErrorMessageCode.PRESCRIPTION_NOT_FOUND, HttpStatus.NOT_FOUND),
    PRESCRIPTION_ALREADY_SIGNED("PRESCRIPTION_ALREADY_SIGNED", ClinicalErrorMessageCode.PRESCRIPTION_ALREADY_SIGNED, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
