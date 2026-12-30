package com.shms.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Shared exception error codes linking a stable machine code, an {@link ErrorMessageCode} key,
 * and the corresponding HTTP status returned to the frontend.
 */
@Getter
@RequiredArgsConstructor
public enum CommonErrorCode implements ErrorCode {

    INTERNAL_ERROR("COMMON_INTERNAL_ERROR", ErrorMessageCode.INTERNAL_ERROR, HttpStatus.INTERNAL_SERVER_ERROR),
    BAD_REQUEST("COMMON_BAD_REQUEST", ErrorMessageCode.BAD_REQUEST, HttpStatus.BAD_REQUEST),
    VALIDATION_FAILED("COMMON_VALIDATION_FAILED", ErrorMessageCode.VALIDATION_FAILED, HttpStatus.BAD_REQUEST),
    RESOURCE_NOT_FOUND("COMMON_RESOURCE_NOT_FOUND", ErrorMessageCode.RESOURCE_NOT_FOUND, HttpStatus.NOT_FOUND),
    CONFLICT("COMMON_CONFLICT", ErrorMessageCode.CONFLICT, HttpStatus.CONFLICT),
    FORBIDDEN("COMMON_FORBIDDEN", ErrorMessageCode.FORBIDDEN, HttpStatus.FORBIDDEN),
    UNAUTHORIZED("COMMON_UNAUTHORIZED", ErrorMessageCode.UNAUTHORIZED, HttpStatus.UNAUTHORIZED),
    DUPLICATE_REQUEST("COMMON_DUPLICATE_REQUEST", ErrorMessageCode.DUPLICATE_REQUEST, HttpStatus.CONFLICT),
    SERVICE_UNAVAILABLE("COMMON_SERVICE_UNAVAILABLE", ErrorMessageCode.SERVICE_UNAVAILABLE, HttpStatus.SERVICE_UNAVAILABLE);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
