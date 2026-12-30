package com.shms.workflow.application.util;

import com.shms.workflow.domain.model.WorkflowTask;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WorkflowGuardUtilsTest {

    @Test
    void canSkip_shouldAllowOnlyOptionalPendingOrReadyTaskWithReason() {
        WorkflowTask optionalTask = WorkflowTask.builder().requiredFlag(false).status("READY").build();
        WorkflowTask requiredTask = WorkflowTask.builder().requiredFlag(true).status("READY").build();
        WorkflowTask runningTask = WorkflowTask.builder().requiredFlag(false).status("IN_PROGRESS").build();

        assertTrue(WorkflowGuardUtils.canSkip(optionalTask, "Patient declined optional counseling"));
        assertFalse(WorkflowGuardUtils.canSkip(optionalTask, "  "));
        assertFalse(WorkflowGuardUtils.canSkip(requiredTask, "Reason"));
        assertFalse(WorkflowGuardUtils.canSkip(runningTask, "Reason"));
    }
}
