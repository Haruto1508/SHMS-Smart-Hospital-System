package com.shms.workflow.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.workflow.application.util.WorkflowGuardUtils;
import com.shms.workflow.domain.exception.WorkflowErrorCode;
import com.shms.workflow.domain.model.WorkflowTask;
import com.shms.workflow.infrastructure.persistence.WorkflowTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Performs an authorized skip on an eligible optional workflow task with audit reason.
 */
@Service
@RequiredArgsConstructor
public class SkipWorkflowTaskUseCase {

    private final WorkflowTaskRepository taskRepository;

    @Transactional
    public WorkflowTask execute(UUID taskId, String reason, UUID approvedBy) {
        WorkflowTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(WorkflowErrorCode.TASK_NOT_FOUND));

        if (!WorkflowGuardUtils.canSkip(task, reason)) {
            throw new ConflictException(WorkflowErrorCode.SKIP_NOT_ALLOWED);
        }

        task.setStatus("SKIPPED");
        task.setSkipReason(reason.trim());
        task.setApprovedBy(approvedBy);
        task.setCompletedAt(Instant.now());
        return taskRepository.save(task);
    }
}
