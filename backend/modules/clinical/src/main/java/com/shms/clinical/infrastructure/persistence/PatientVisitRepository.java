package com.shms.clinical.infrastructure.persistence;

import com.shms.clinical.domain.model.PatientVisit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PatientVisitRepository extends JpaRepository<PatientVisit, UUID> {
    boolean existsByAppointmentId(UUID appointmentId);
}
