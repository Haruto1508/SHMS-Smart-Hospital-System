package com.shms.workflow.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.workflow.domain.exception.WorkflowErrorCode;
import com.shms.workflow.domain.model.WorkflowTask;
import com.shms.workflow.infrastructure.persistence.WorkflowTaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CompleteWorkflowTaskUseCase {

    private final WorkflowTaskRepository taskRepository;

    @Transactional
    public WorkflowTask execute(UUID taskId) {
        WorkflowTask task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException(WorkflowErrorCode.TASK_NOT_FOUND));
        if (!"READY".equals(task.getStatus()) && !"IN_PROGRESS".equals(task.getStatus())) {
            throw new ConflictException(WorkflowErrorCode.INVALID_STATE);
        }
        task.setStatus("COMPLETED");
        task.setCompletedAt(Instant.now());
        return taskRepository.save(task);
    }
}
