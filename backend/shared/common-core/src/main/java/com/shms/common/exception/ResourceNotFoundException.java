package com.shms.common.exception;

/**
 * Thrown when a requested domain resource cannot be found.
 */
public class ResourceNotFoundException extends BaseBusinessException {

    public ResourceNotFoundException(ErrorCode errorCode, Object... messageArgs) {
        super(errorCode, messageArgs);
    }

    public ResourceNotFoundException(Object... messageArgs) {
        super(CommonErrorCode.RESOURCE_NOT_FOUND, messageArgs);
    }
}
