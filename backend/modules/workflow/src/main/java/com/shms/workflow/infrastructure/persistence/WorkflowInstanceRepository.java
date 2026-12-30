package com.shms.workflow.infrastructure.persistence;

import com.shms.workflow.domain.model.WorkflowInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, UUID> {
    Optional<WorkflowInstance> findByVisitId(UUID visitId);
}
