package com.shms.workflow.application.util;

import com.shms.workflow.domain.model.WorkflowTask;

import java.util.Set;

/**
 * Guard utility enforcing workflow transition and authorized-skip invariants.
 */
public final class WorkflowGuardUtils {

    private static final Set<String> SKIPPABLE_STATUSES = Set.of("PENDING", "BLOCKED", "READY");

    private WorkflowGuardUtils() {
        // Utility class
    }

    /**
     * Returns {@code true} only if the task is optional and has not started or completed.
     */
    public static boolean canSkip(WorkflowTask task, String reason) {
        return !task.isRequiredFlag()
                && SKIPPABLE_STATUSES.contains(task.getStatus())
                && reason != null
                && !reason.isBlank();
    }
}
