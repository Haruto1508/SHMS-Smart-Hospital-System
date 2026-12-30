package com.shms.clinical.application.usecase;

import com.shms.clinical.domain.exception.ClinicalErrorCode;
import com.shms.clinical.domain.model.Prescription;
import com.shms.clinical.infrastructure.persistence.PrescriptionRepository;
import com.shms.common.exception.ConflictException;
import com.shms.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Signs a DRAFT prescription, locking it as immutable before Pharmacy review.
 */
@Service
@RequiredArgsConstructor
public class SignPrescriptionUseCase {

    private final PrescriptionRepository prescriptionRepository;

    @Transactional
    public Prescription execute(UUID prescriptionId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new ResourceNotFoundException(ClinicalErrorCode.PRESCRIPTION_NOT_FOUND));

        if (!"DRAFT".equals(prescription.getStatus())) {
            throw new ConflictException(ClinicalErrorCode.PRESCRIPTION_ALREADY_SIGNED);
        }

        prescription.setStatus("SIGNED");
        prescription.setSignedAt(Instant.now());
        return prescriptionRepository.save(prescription);
    }
}
