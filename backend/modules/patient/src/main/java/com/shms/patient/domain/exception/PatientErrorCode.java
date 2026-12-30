package com.shms.patient.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain error codes for the Patient Service.
 */
@Getter
@RequiredArgsConstructor
public enum PatientErrorCode implements ErrorCode {

    PATIENT_NOT_FOUND("PATIENT_NOT_FOUND", PatientErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    DUPLICATE_IDENTIFIER("PATIENT_IDENTIFIER_DUPLICATED", PatientErrorMessageCode.DUPLICATE_IDENTIFIER, HttpStatus.CONFLICT),
    DUPLICATE_PROFILE("PATIENT_PROFILE_DUPLICATED", PatientErrorMessageCode.DUPLICATE_PROFILE, HttpStatus.CONFLICT),
    ACCOUNT_ALREADY_LINKED("PATIENT_ACCOUNT_ALREADY_LINKED", PatientErrorMessageCode.ACCOUNT_ALREADY_LINKED, HttpStatus.CONFLICT),
    SELF_GUARDIAN_NOT_ALLOWED("PATIENT_SELF_GUARDIAN", PatientErrorMessageCode.SELF_GUARDIAN, HttpStatus.BAD_REQUEST),
    GUARDIAN_ALREADY_EXISTS("PATIENT_GUARDIAN_EXISTS", PatientErrorMessageCode.GUARDIAN_EXISTS, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
