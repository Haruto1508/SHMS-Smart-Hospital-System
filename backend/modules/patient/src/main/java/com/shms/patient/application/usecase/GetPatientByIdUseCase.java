package com.shms.patient.application.usecase;

import com.shms.common.exception.ResourceNotFoundException;
import com.shms.patient.domain.exception.PatientErrorCode;
import com.shms.patient.domain.model.Patient;
import com.shms.patient.infrastructure.persistence.PatientRepository;
import com.shms.patient.presentation.response.PatientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Use case for retrieving a single patient profile by ID.
 */
@Service
@RequiredArgsConstructor
public class GetPatientByIdUseCase {

    private final PatientRepository patientRepository;

    @Transactional(readOnly = true)
    public PatientResponse execute(UUID patientId) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException(PatientErrorCode.PATIENT_NOT_FOUND));
        return PatientResponse.from(patient);
    }
}
