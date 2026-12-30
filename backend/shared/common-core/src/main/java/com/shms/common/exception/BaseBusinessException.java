package com.shms.common.exception;

import lombok.Getter;

/**
 * Base runtime exception for all SHMS business and domain errors.
 * Always carries an {@link ErrorCode} backed by an i18n message key.
 */
@Getter
public class BaseBusinessException extends RuntimeException {

    private final ErrorCode errorCode;
    private final Object[] messageArgs;

    /**
     * Creates a business exception using the error code's message key.
     */
    public BaseBusinessException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode.getMessageKey());
        this.errorCode = errorCode;
        this.messageArgs = messageArgs;
    }

    /**
     * Creates a business exception preserving the underlying cause.
     */
    public BaseBusinessException(ErrorCode errorCode, Throwable cause, Object... messageArgs) {
        super(errorCode.getMessageKey(), cause);
        this.errorCode = errorCode;
        this.messageArgs = messageArgs;
    }
}
