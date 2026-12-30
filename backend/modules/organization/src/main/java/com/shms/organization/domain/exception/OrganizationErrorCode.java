package com.shms.organization.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum OrganizationErrorCode implements ErrorCode {
    NOT_FOUND("ORG_NOT_FOUND", "org.error.not_found", HttpStatus.NOT_FOUND),
    DUPLICATE_CODE("ORG_DUPLICATE_CODE", "org.error.duplicate_code", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
