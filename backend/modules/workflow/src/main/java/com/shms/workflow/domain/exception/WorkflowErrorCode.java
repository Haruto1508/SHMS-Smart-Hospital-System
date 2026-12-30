package com.shms.workflow.domain.exception;

import com.shms.common.exception.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum WorkflowErrorCode implements ErrorCode {

    TASK_NOT_FOUND("WORKFLOW_TASK_NOT_FOUND", "workflow.error.task_not_found", HttpStatus.NOT_FOUND),
    SKIP_NOT_ALLOWED("WORKFLOW_TASK_SKIP_NOT_ALLOWED", "workflow.error.skip_not_allowed", HttpStatus.CONFLICT),
    INVALID_STATE("WORKFLOW_INVALID_STATE", "workflow.error.invalid_state", HttpStatus.CONFLICT);

    private final String code;
    private final String messageKey;
    private final HttpStatus httpStatus;
}
