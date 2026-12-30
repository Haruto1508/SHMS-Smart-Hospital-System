package com.shms.scheduling.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "staff_assignments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffAssignment {

    @Id
    private UUID id;

    @Column(name = "shift_id", nullable = false)
    private UUID shiftId;

    @Column(name = "staff_id", nullable = false)
    private UUID staffId;

    @Column(name = "assigned_role", nullable = false, length = 40)
    private String assignedRole;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "absence_reason", length = 300)
    private String absenceReason;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
