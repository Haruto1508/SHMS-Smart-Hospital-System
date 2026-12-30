package com.shms.common.exception;

/**
 * Thrown when an authenticated actor lacks permission or resource scope.
 */
public class ForbiddenException extends BaseBusinessException {

    public ForbiddenException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode, messageArgs);
    }

    public ForbiddenException() {
        super(CommonErrorCode.FORBIDDEN);
    }
}
