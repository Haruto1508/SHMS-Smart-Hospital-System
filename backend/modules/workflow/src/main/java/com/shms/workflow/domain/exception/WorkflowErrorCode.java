package com.shms.workflow.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Domain exception error codes for the workflow module mapped to {@link WorkflowErrorMessageCode} keys.
 */
@Getter
@RequiredArgsConstructor
public enum WorkflowErrorCode implements ErrorCode {

    TASK_NOT_FOUND("WORKFLOW_TASK_NOT_FOUND", WorkflowErrorMessageCode.TASK_NOT_FOUND, HttpStatus.NOT_FOUND),
    SKIP_NOT_ALLOWED("WORKFLOW_TASK_SKIP_NOT_ALLOWED", WorkflowErrorMessageCode.SKIP_NOT_ALLOWED, HttpStatus.CONFLICT),
    INVALID_STATE("WORKFLOW_INVALID_STATE", WorkflowErrorMessageCode.INVALID_STATE, HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}