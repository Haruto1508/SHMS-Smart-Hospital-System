package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.exception.ClinicalErrorCode;
import com.shms.clinical.domain.model.PatientVisit;
import com.shms.clinical.infrastructure.persistence.PatientVisitRepository;
import com.shms.common.exception.ConflictException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Creates a PatientVisit aggregate with 4 independent status dimensions.
 * Guarantees at most one visit per booked appointment.
 */
@Service
@RequiredArgsConstructor
public class CreatePatientVisitUseCase {

    private final PatientVisitRepository visitRepository;

    @Transactional
    public PatientVisit execute(UUID patientId, UUID appointmentId, String source) {
        if (appointmentId != null && visitRepository.existsByAppointmentId(appointmentId)) {
            throw new ConflictException(ClinicalErrorCode.DUPLICATE_VISIT);
        }
        Instant now = Instant.now();
        return visitRepository.save(PatientVisit.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .appointmentId(appointmentId)
                .source(source == null ? (appointmentId != null ? "APPOINTMENT" : "WALK_IN") : source.trim().toUpperCase())
                .clinicalStatus("REGISTERED")
                .financialStatus("PENDING")
                .pharmacyStatus("PENDING")
                .operationalStatus("OPEN")
                .createdAt(now)
                .updatedAt(now)
                .build());
    }
}
