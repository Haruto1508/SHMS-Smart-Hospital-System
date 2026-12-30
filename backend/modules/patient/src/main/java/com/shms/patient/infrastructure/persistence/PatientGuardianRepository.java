package com.shms.patient.infrastructure.persistence;

import com.shms.patient.domain.model.PatientGuardian;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

/**
 * Spring Data repository for {@link PatientGuardian}.
 */
public interface PatientGuardianRepository extends JpaRepository<PatientGuardian, UUID> {

    boolean existsByPatientIdAndGuardianPatientIdAndActiveTrue(UUID patientId, UUID guardianPatientId);
}
