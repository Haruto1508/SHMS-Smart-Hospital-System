package com.shms.clinical.domain.model;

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
@Table(name = "service_requests")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceRequest {
    @Id
    private UUID id;

    @Column(name = "encounter_id", nullable = false)
    private UUID encounterId;

    @Column(name = "visit_id", nullable = false)
    private UUID visitId;

    @Column(name = "service_id", nullable = false)
    private UUID serviceId;

    @Column(name = "department_id", nullable = false)
    private UUID departmentId;

    @Column(name = "ordering_doctor_id", nullable = false)
    private UUID orderingDoctorId;

    @Column(name = "clinical_reason", length = 400)
    private String clinicalReason;

    @Column(nullable = false, length = 20)
    private String priority;

    @Column(name = "required_flag", nullable = false)
    private boolean requiredFlag;

    @Column(name = "payment_policy", nullable = false, length = 20)
    private String paymentPolicy;

    @Column(nullable = false, length = 30)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
