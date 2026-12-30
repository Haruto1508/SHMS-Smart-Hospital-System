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
import java.util.UUID;

/**
 * External identifier associated with a patient (e.g., NATIONAL_ID, PASSPORT, INSURANCE_CARD).
 */
@Entity
@Table(name = "patient_identifiers")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PatientIdentifier {

    @Id
    private UUID id;

    @Column(name = "patient_id", nullable = false)
    private UUID patientId;

    @Column(name = "identifier_type", nullable = false, length = 40)
    private String identifierType;

    @Column(name = "identifier_value", nullable = false, length = 100)
    private String identifierValue;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;
}
