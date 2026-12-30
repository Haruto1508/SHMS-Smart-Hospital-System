package com.shms.clinical.domain.model;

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

/**
 * Central outpatient visit aggregate tracking clinical, financial, pharmacy,
 * and operational completion dimensions independently.
 */
@Entity
@Table(name = "patient_visits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientVisit {

    @Id
    private UUID id;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "appointment_id", unique = true)
    private UUID appointmentId;

    @Column(nullable = false, length = 30)
    private String source;

    @Column(name = "clinical_status", nullable = false, length = 40)
    private String clinicalStatus;

    @Column(name = "financial_status", nullable = false, length = 40)
    private String financialStatus;

    @Column(name = "pharmacy_status", nullable = false, length = 40)
    private String pharmacyStatus;

    @Column(name = "operational_status", nullable = false, length = 40)
    private String operationalStatus;

    @Version
    private int version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}
