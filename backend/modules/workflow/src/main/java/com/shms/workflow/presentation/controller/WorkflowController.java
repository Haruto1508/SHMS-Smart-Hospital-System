package com.shms.workflow.presentation.controller;

import com.shms.common.i18n.MessageResolver;
import com.shms.common.response.ApiResponse;
import com.shms.observability.CorrelationConstants;
import com.shms.workflow.application.usecase.CompleteWorkflowTaskUseCase;
import com.shms.workflow.application.usecase.SkipWorkflowTaskUseCase;
import com.shms.workflow.application.usecase.StartWorkflowUseCase;
import com.shms.workflow.domain.model.WorkflowInstance;
import com.shms.workflow.domain.model.WorkflowTask;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

/**
 * REST controller for starting workflows, completing tasks, and authorized skips.
 */
@RestController
@RequestMapping("/api/v1/workflows")
@RequiredArgsConstructor
public class WorkflowController {

    private final StartWorkflowUseCase startWorkflowUseCase;
    private final CompleteWorkflowTaskUseCase completeWorkflowTaskUseCase;
    private final SkipWorkflowTaskUseCase skipWorkflowTaskUseCase;
    private final MessageResolver messageResolver;

    @PostMapping("/instances")
    @PreAuthorize("hasAnyRole('SYSTEM', 'RECEPTIONIST', 'ADMIN')")
    public ResponseEntity<ApiResponse<WorkflowInstance>> startWorkflow(
            @RequestParam UUID visitId,
            @RequestParam UUID patientId,
            @RequestParam(required = false) String definitionCode,
            @RequestHeader(value = CorrelationConstants.HEADER_CORRELATION_ID, required = false) String correlationId) {
        WorkflowInstance data = startWorkflowUseCase.execute(visitId, patientId, definitionCode, correlationId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.ok(HttpStatus.CREATED.value(), messageResolver.resolve("workflow.journey.retrieved"), data));
    }

    @PostMapping("/tasks/{taskId}/complete")
    public ResponseEntity<ApiResponse<WorkflowTask>> completeTask(@PathVariable UUID taskId) {
        WorkflowTask data = completeWorkflowTaskUseCase.execute(taskId);
        return ResponseEntity.ok(ApiResponse.ok(
                HttpStatus.OK.value(), messageResolver.resolve("workflow.journey.retrieved"), data));
    }

    @PostMapping("/tasks/{taskId}/skip")
    @PreAuthorize("hasAnyRole('DOCTOR', 'DEPARTMENT_MANAGER')")
    public ResponseEntity<ApiResponse<WorkflowTask>> skipTask(
            @PathVariable UUID taskId,
            @RequestParam String reason,
            @RequestParam UUID approvedBy) {
        WorkflowTask data = skipWorkflowTaskUseCase.execute(taskId, reason, approvedBy);
        return ResponseEntity.ok(ApiResponse.ok(
                HttpStatus.OK.value(), messageResolver.resolve("workflow.task.skipped"), data));
    }
}
