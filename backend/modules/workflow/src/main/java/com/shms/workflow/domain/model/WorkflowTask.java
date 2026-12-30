package com.shms.workflow.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "workflow_tasks")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowTask {

    @Id
    private UUID id;

    @Column(name = "instance_id", nullable = false)
    private UUID instanceId;

    @Column(name = "task_type", nullable = false, length = 60)
    private String taskType;

    @Column(name = "department_id")
    private UUID departmentId;

    @Column(name = "room_id")
    private UUID roomId;

    @Column(name = "assigned_staff_id")
    private UUID assignedStaffId;

    @Column(name = "required_flag", nullable = false)
    private boolean requiredFlag;

    @Column(nullable = false)
    private int priority;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @Column(name = "skip_reason", length = 400)
    private String skipReason;

    @Column(name = "approved_by")
    private UUID approvedBy;

    @Version
    private int version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
