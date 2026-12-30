package com.shms.reception.domain.model;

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
@Table(name = "queue_tickets")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class QueueTicket {

    @Id
    private UUID id;

    @Column(name = "check_in_id", nullable = false)
    private UUID checkInId;

    @Column(name = "patient_visit_id")
    private UUID patientVisitId;

    @Column(name = "workflow_task_id")
    private UUID workflowTaskId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "room_id", nullable = false)
    private UUID roomId;

    @Column(name = "queue_number", nullable = false, length = 20)
    private String queueNumber;

    @Column(nullable = false)
    private int priority;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "missed_count", nullable = false)
    private int missedCount;

    @Column(name = "requeue_reason", length = 300)
    private String requeueReason;

    @Column(name = "assigned_staff_id")
    private UUID assignedStaffId;

    @Version
    private int version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "called_at")
    private Instant calledAt;

    @Column(name = "started_at")
    private Instant startedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
