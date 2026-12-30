package com.shms.patient.domain.model;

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
import java.time.LocalDate;
import java.util.UUID;

/**
 * Authorized relative or legal guardian relationship for delegated patient record access.
 */
@Entity
@Table(name = "patient_guardians")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientGuardian {

    @Id
    private UUID id;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "guardian_patient_id", nullable = false)
    private UUID guardianPatientId;

    @Column(nullable = false, length = 40)
    private String relationship;

    @Column(name = "access_scope", nullable = false, length = 40)
    private String accessScope;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
