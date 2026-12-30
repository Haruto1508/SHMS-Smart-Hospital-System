package com.shms.patient.application.usecase;

import com.shms.common.exception.BaseBusinessException;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.patient.domain.exception.PatientErrorCode;
import com.shms.patient.domain.model.PatientGuardian;
import com.shms.patient.infrastructure.persistence.PatientGuardianRepository;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.request.AddGuardianRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for authorizing a relative or legal guardian to access a patient's record.
 */
@Service
@RequiredArgsConstructor
public class AddGuardianUseCase {

    private final PatientRepository patientRepository;
    private final PatientGuardianRepository guardianRepository;

    @Transactional
    public UUID execute(UUID patientId, AddGuardianRequest request) {
        if (patientId.equals(request.getGuardianPatientId())) {
            throw new BaseBusinessException(PatientErrorCode.SELF_GUARDIAN_NOT_ALLOWED);
        }
        ensurePatientExists(patientId);
        ensurePatientExists(request.getGuardianPatientId());

        if (guardianRepository.existsByPatientIdAndGuardianPatientIdAndActiveTrue(
                patientId, request.getGuardianPatientId())) {
            throw new ConflictException(PatientErrorCode.GUARDIAN_ALREADY_EXISTS);
        }

        PatientGuardian guardian = PatientGuardian.builder()
                .id(UUID.randomUUID())
                .patientId(patientId)
                .guardianPatientId(request.getGuardianPatientId())
                .relationship(request.getRelationship().trim().toUpperCase())
                .accessScope(request.getAccessScope() == null ? "READ_RECORD" : request.getAccessScope().trim().toUpperCase())
                .validUntil(request.getValidUntil())
                .active(true)
                .createdAt(Instant.now())
                .build();

        return guardianRepository.save(guardian).getId();
    }

    private void ensurePatientExists(UUID id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException(PatientErrorCode.PATIENT_NOT_FOUND);
        }
    }
}
