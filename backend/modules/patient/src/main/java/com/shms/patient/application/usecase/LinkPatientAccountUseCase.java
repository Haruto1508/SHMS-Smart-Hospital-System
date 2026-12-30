package com.shms.patient.application.usecase;

import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import com.shms.patient.domain.exception.PatientErrorCode;
import com.shms.patient.domain.model.Patient;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.request.LinkAccountRequest;
import com.shms.patient.presentation.response.PatientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Use case for linking a verified Keycloak account to an existing walk-in patient profile.
 */
@Service
@RequiredArgsConstructor
public class LinkPatientAccountUseCase {

    private final PatientRepository patientRepository;

    @Transactional
    public PatientResponse execute(UUID patientId, LinkAccountRequest request) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(PatientErrorCode.PATIENT_NOT_FOUND));

        String userId = request.getKeycloakUserId().trim();
        if (patient.getKeycloakUserId() != null || patientRepository.existsByKeycloakUserId(userId)) {
            throw new ConflictException(PatientErrorCode.ACCOUNT_ALREADY_LINKED);
        }

        patient.setKeycloakUserId(userId);
        patient.setIdentityVerified(true);
        patient.setUpdatedAt(Instant.now());

        return PatientResponse.from(patientRepository.save(patient));
    }
}
