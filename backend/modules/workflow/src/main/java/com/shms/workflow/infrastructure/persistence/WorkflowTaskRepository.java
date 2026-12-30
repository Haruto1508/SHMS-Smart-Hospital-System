package com.shms.workflow.infrastructure.persistence;

import com.shms.workflow.domain.model.WorkflowTask;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface WorkflowTaskRepository extends JpaRepository<WorkflowTask, UUID> {
}
