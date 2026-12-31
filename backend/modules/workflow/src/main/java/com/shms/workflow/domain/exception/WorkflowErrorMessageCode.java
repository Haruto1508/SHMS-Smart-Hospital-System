package com.shms.workflow.domain.exception;

/**
 * Centralized exception message keys for the workflow module.
 */
public final class WorkflowErrorMessageCode {

    private WorkflowErrorMessageCode() {
        // Constants holder
    }

    public static final String TASK_NOT_FOUND = "workflow.error.task_not_found";
    public static final String SKIP_NOT_ALLOWED = "workflow.error.skip_not_allowed";
    public static final String INVALID_STATE = "workflow.error.invalid_state";
}