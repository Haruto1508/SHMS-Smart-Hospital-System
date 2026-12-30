package com.shms.common.exception;

/**
 * Thrown when a command violates concurrency, uniqueness, or state-transition invariants.
 */
public class ConflictException extends BaseBusinessException {

    public ConflictException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode, messageArgs);
    }

    public ConflictException(Object... messageArgs) {
        super(CommonErrorCode.CONFLICT, messageArgs);
    }
}
