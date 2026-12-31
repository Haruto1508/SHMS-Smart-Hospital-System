package com.shms.organization.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the organization module mapped to {@link OrganizationErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum OrganizationErrorCode implements ErrorCode {

    NOT_FOUND("ORG_NOT_FOUND", OrganizationErrorMessageCode.NOT_FOUND, HttpStatus.NOT_FOUND),
    DUPLICATE_CODE("ORG_DUPLICATE_CODE", OrganizationErrorMessageCode.DUPLICATE_CODE, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}