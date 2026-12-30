package com.shms.workflow.application.usecase;

import com.shms.workflow.domain.model.WorkflowInstance;
import com.shms.workflow.infrastructure.persistence.WorkflowInstanceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Starts a persistent workflow instance for a newly created PatientVisit (idempotent by visitId).
 */
@Service
@RequiredArgsConstructor
public class StartWorkflowUseCase {

    private final WorkflowInstanceRepository instanceRepository;

    @Transactional
    public WorkflowInstance execute(UUID visitId, UUID patientId, String definitionCode, String correlationId) {
        return instanceRepository.findByVisitId(visitId).orElseGet(() ->
                instanceRepository.save(WorkflowInstance.builder()
                        .id(UUID.randomUUID())
                        .visitId(visitId)
                        .patientId(patientId)
                        .definitionCode(definitionCode == null ? "OUTPATIENT_V1" : definitionCode.trim().toUpperCase())
                        .definitionVersion(1)
                        .status("RUNNING")
                        .correlationId(correlationId)
                        .startedAt(Instant.now())
                        .build()));
    }
}
